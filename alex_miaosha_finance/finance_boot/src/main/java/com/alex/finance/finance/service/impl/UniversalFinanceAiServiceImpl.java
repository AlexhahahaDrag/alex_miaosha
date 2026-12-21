package com.alex.finance.finance.service.impl;

import com.alex.api.ai.api.AiAnalyzeApi;
import com.alex.api.ai.vo.AiAnalyzeReq;
import com.alex.api.ai.vo.AiAnalyzeResp;
import com.alex.api.finance.vo.finance.UniversalFinanceAiParseReq;
import com.alex.api.finance.vo.finance.UniversalFinanceAiParseVo;
import com.alex.api.finance.vo.finance.UniversalFinanceAiStageVo;
import com.alex.api.user.userInfo.UserUtils;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.base.common.Result;
import com.alex.common.utils.date.DateUtils;
import com.alex.finance.finance.service.UniversalFinanceAiService;
import com.alex.finance.prepaidCardInfoT.entity.PrepaidCardInfoT;
import com.alex.finance.prepaidCardInfoT.mapper.PrepaidCardInfoTMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * description: 通用智能记账服务实现类 (AI大模型抽取 + 规则正则词库降级兜底 + 预付卡/归属人联动)
 * author: alex
 * createDate: 2026-10-19
 * version: 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UniversalFinanceAiServiceImpl implements UniversalFinanceAiService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateUtils.FORMATTER_YYYY_MM_DD_HH_MM_SS;
    private static final String SCENE_AUTO_DETECT = "AUTO_DETECT";
    private static final String SCENE_DAILY_EXPENSE = "DAILY_EXPENSE";
    private static final String SCENE_SHOP_RECEIPT = "SHOP_RECEIPT";
    private static final String SCENE_PREPAID_CARD = "PREPAID_CARD";
    private static final String DIR_EXPENSE = "expense";
    private static final String STAGE_COMPLETE = "COMPLETE";
    private static final String ENGINE_LOCAL_FALLBACK = "LOCAL_REGEX_FALLBACK";
    private static final String SOURCE_PREPAID_CARD = "prepaid_card";
    private static final String SOURCE_PREPAID_CARD_NAME = "预付卡";

    // 金额提取正则 (线性扫描无回溯)
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("\\d+(?:\\.\\d{1,2})?");
    private static final Pattern QUANTITY_PATTERN = Pattern.compile("[x*X]?(\\d+)");

    private final AiAnalyzeApi aiAnalyzeApi;
    private final UserUtils userUtils;
    private final PrepaidCardInfoTMapper prepaidCardInfoTMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private record UserContext(Long belongTo, String belongToName) {
    }

    private record LabelRule(String code, String name, String... keywords) {
        boolean matches(String text) {
            for (String kw : keywords) {
                if (text.contains(kw)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final List<LabelRule> PAYMENT_SOURCE_RULES = List.of(
            new LabelRule("zfb", "支付宝", "支付宝", "zfb", "花呗"),
            new LabelRule("xj", "现金", "现金", "现钞"),
            new LabelRule("yhk", "银行卡", "银行卡", "招商", "工行", "建行", "农行", "刷卡"),
            new LabelRule("mt", "美团", "美团"),
            new LabelRule(SOURCE_PREPAID_CARD, SOURCE_PREPAID_CARD_NAME, "预付卡", "储值卡", "星礼卡", "会员卡")
    );

    private static final List<LabelRule> INCOME_CATEGORY_RULES = List.of(
            new LabelRule("salary", "工资收入", "工资", "薪水", "薪酬"),
            new LabelRule("financial", "理财收益", "理财", "基金", "股票", "收益", "利息")
    );

    private static final List<LabelRule> EXPENSE_CATEGORY_RULES = List.of(
            new LabelRule("catering", "餐饮美食", "吃", "饭", "餐", "外卖", "咖啡", "奶茶", "肯德基", "麦当劳", "星巴克", "火锅", "烧烤", "酒"),
            new LabelRule("traffic", "交通出行", "打车", "滴滴", "地铁", "公交", "加油", "停车", "高铁", "机票", "出行"),
            new LabelRule("daily", "日用百货", "超市", "便利店", "小票", "买菜", "纸巾", "洗发", "日用", "山姆", "沃尔玛"),
            new LabelRule("shopping", "服饰美容", "衣服", "裤", "鞋", "护肤", "口红", "购物"),
            new LabelRule("recreation", "文娱休闲", "电影", "游戏", "KTV", "旅游", "门票"),
            new LabelRule("medical", "医疗保健", "药", "医院", "挂号", "诊所", "体检"),
            new LabelRule("housing", "居家生活", "房租", "物业", "水电", "燃气", "宽带")
    );

    @Override
    public UniversalFinanceAiParseVo parseLedger(UniversalFinanceAiParseReq req) {
        if (req == null || StringUtils.isBlank(req.getText())) {
            return buildDefaultVo(req);
        }

        String rawText = req.getText().trim();
        String requestedScene = normalizeScene(req.getScene());

        UniversalFinanceAiParseVo vo = new UniversalFinanceAiParseVo();
        boolean aiParsed = tryExtractWithAi(rawText, requestedScene, vo, "");

        if (!aiParsed || vo.getAmount() == null) {
            extractWithLocalRules(rawText, requestedScene, vo);
        }

        fillBelongToAndUser(req, vo);
        matchPrepaidCardIfApplicable(rawText, vo);
        applyDefaultFallbacks(vo);

        return vo;
    }

    @Override
    public SseEmitter parseLedgerStream(UniversalFinanceAiParseReq req) {
        SseEmitter emitter = new SseEmitter(60_000L);
        UserContext userCtx = resolveInitialUser(req);
        CompletableFuture.runAsync(() -> runStreamParsing(emitter, req, userCtx));
        return emitter;
    }

    private UserContext resolveInitialUser(UniversalFinanceAiParseReq req) {
        Long belongTo = req != null ? req.getBelongTo() : null;
        if (belongTo != null || userUtils == null) {
            return new UserContext(belongTo, null);
        }
        try {
            TUserVo loginUser = userUtils.getLoginUser();
            if (loginUser != null) {
                String name = StringUtils.isNotBlank(loginUser.getNickName())
                        ? loginUser.getNickName()
                        : loginUser.getUsername();
                return new UserContext(loginUser.getId(), name);
            }
        } catch (Exception e) {
            log.debug("Resolve initial login user failed: {}", e.getMessage());
        }
        return new UserContext(null, null);
    }

    private void runStreamParsing(SseEmitter emitter, UniversalFinanceAiParseReq req, UserContext userCtx) {
        try {
            if (req == null || StringUtils.isBlank(req.getText())) {
                UniversalFinanceAiParseVo defaultVo = buildDefaultVo(req);
                applyUserContext(defaultVo, userCtx);
                sendStage(emitter, STAGE_COMPLETE, 100, "输入为空，已赋予默认初始化结构", defaultVo);
                emitter.complete();
                return;
            }

            String rawText = req.getText().trim();
            String requestedScene = normalizeScene(req.getScene());

            sendStage(emitter, "SCENE_ANALYSIS", 15, "正在分析记账场景与语境特征...", null);

            UniversalFinanceAiParseVo vo = new UniversalFinanceAiParseVo();
            sendStage(emitter, "EXTRACTING_AMOUNT", 40, "正在提取收支金额与关键语义要素...", null);

            boolean aiParsed = tryExtractWithAi(rawText, requestedScene, vo, "Stream ");
            if (!aiParsed || vo.getAmount() == null) {
                extractWithLocalRules(rawText, requestedScene, vo);
            }

            sendStage(emitter, "STRUCTURING_ITEMS", 70, "正在解析条目明细与消费类别...", vo);
            sendStage(emitter, "MATCHING_ENTITIES", 90, "正在匹配支付账户与归属人...", vo);

            if (userCtx.belongTo() != null) {
                applyUserContext(vo, userCtx);
            } else {
                fillBelongToAndUser(req, vo);
            }
            matchPrepaidCardIfApplicable(rawText, vo);
            applyDefaultFallbacks(vo);

            sendStage(emitter, STAGE_COMPLETE, 100, "智能记账解析完成", vo);
            sendCompleteEvent(emitter, vo);
            emitter.complete();
        } catch (Exception e) {
            handleStreamError(emitter, req, userCtx, e);
        }
    }

    private String normalizeScene(String scene) {
        return StringUtils.isNotBlank(scene) ? scene.trim().toUpperCase() : SCENE_AUTO_DETECT;
    }

    private boolean tryExtractWithAi(String rawText, String requestedScene, UniversalFinanceAiParseVo vo, String logPrefix) {
        if (aiAnalyzeApi == null) {
            return false;
        }
        try {
            return extractWithAi(rawText, requestedScene, vo);
        } catch (Exception e) {
            log.warn("UniversalFinanceAiService {}AI parse failed, fallback to rule engine: {}", logPrefix, e.getMessage());
            return false;
        }
    }

    private void applyDefaultFallbacks(UniversalFinanceAiParseVo vo) {
        if (StringUtils.isBlank(vo.getInfoDate())) {
            vo.setInfoDate(DateUtils.now().format(DATE_TIME_FORMATTER));
        }
        if (StringUtils.isBlank(vo.getIncomeAndExpenses())) {
            vo.setIncomeAndExpenses(DIR_EXPENSE);
        }
        if (StringUtils.isBlank(vo.getTargetScene())) {
            vo.setTargetScene(SCENE_DAILY_EXPENSE);
        }
    }

    private void applyUserContext(UniversalFinanceAiParseVo vo, UserContext userCtx) {
        if (userCtx.belongTo() != null) {
            vo.setBelongTo(userCtx.belongTo());
            vo.setBelongToName(userCtx.belongToName());
        }
    }

    private void sendCompleteEvent(SseEmitter emitter, UniversalFinanceAiParseVo vo) {
        try {
            emitter.send(SseEmitter.event().name("complete").data(
                    UniversalFinanceAiStageVo.builder()
                            .stage(STAGE_COMPLETE)
                            .progress(100)
                            .message("智能记账解析完成")
                            .partialData(vo)
                            .build()
            ));
        } catch (Exception e) {
            log.debug("Send SSE complete event failed: {}", e.getMessage());
        }
    }

    private void handleStreamError(SseEmitter emitter, UniversalFinanceAiParseReq req, UserContext userCtx, Exception e) {
        log.error("UniversalFinanceAiService parseLedgerStream error", e);
        try {
            UniversalFinanceAiParseVo fallbackVo = buildDefaultVo(req);
            applyUserContext(fallbackVo, userCtx);
            sendStage(emitter, STAGE_COMPLETE, 100, "解析已降级为本地规则完成", fallbackVo);
            emitter.complete();
        } catch (Exception ex) {
            emitter.completeWithError(ex);
        }
    }

    private void sendStage(SseEmitter emitter, String stage, int progress, String message, UniversalFinanceAiParseVo partialData) {
        try {
            UniversalFinanceAiStageVo stageVo = UniversalFinanceAiStageVo.builder()
                    .stage(stage)
                    .progress(progress)
                    .message(message)
                    .partialData(partialData)
                    .build();
            emitter.send(SseEmitter.event().name("stage").data(stageVo));
        } catch (Exception e) {
            log.warn("Send SSE stage event failed: {}", e.getMessage());
        }
    }

    /**
     * AI 调用抽取结构化字段
     */
    private boolean extractWithAi(String rawText, String requestedScene, UniversalFinanceAiParseVo vo) {
        String prompt = "你是一个全能个人财务与商业小票智能记账助理。请深入分析用户的记账描述、购物小票文本或预付卡消费充值记录，提取记账要素并返回严格纯 JSON 对象（不要使用 Markdown 代码块，不要包含 ```json 标签，直接返回 { 开头 } 结尾的 JSON 字符串）。\n\n"
                + "【场景判断】：\n"
                + "- DAILY_EXPENSE：日常收支（餐饮外卖、交通出行、日用百货、工资收入、理财等）\n"
                + "- SHOP_RECEIPT：购物小票/超市餐饮收银单（包含商品列表、单价、数量、总计）\n"
                + "- PREPAID_CARD：预付卡/储值卡/会员卡/礼品卡刷卡消费或充值\n\n"
                + "【JSON 规范】：\n"
                + "{\n"
                + "  \"targetScene\": \"DAILY_EXPENSE 或 SHOP_RECEIPT 或 PREPAID_CARD\",\n"
                + "  \"incomeAndExpenses\": \"expense(支出) 或 income(收入)\",\n"
                + "  \"amount\": 数字金额(如 128.50，纯数字无单位),\n"
                + "  \"name\": \"账目名称、商户名或消费项目(如：麦当劳、全家便利店、打车费、山姆会员卡充值)\",\n"
                + "  \"typeCode\": \"类别编码(建议从: catering(餐饮美食), traffic(交通出行), daily(日用百货), shopping(购物), recreation(休闲娱乐), medical(医疗保健), housing(居家物业), salary(工资薪水), financial(理财收益), other(其他) 中选择)\",\n"
                + "  \"typeName\": \"类别显示名(如：餐饮美食、交通出行、日用百货等)\",\n"
                + "  \"fromSource\": \"支付方式编码(wx(微信), zfb(支付宝), yhk(银行卡), xj(现金), prepaid_card(预付卡), mt(美团), other(其他))\",\n"
                + "  \"fromSourceName\": \"支付方式显示名称(如：微信、支付宝、银行卡、现金等)\",\n"
                + "  \"infoDate\": \"发生时间(格式 yyyy-MM-dd HH:mm:ss，如未说明年份请结合当前年份推断，未提及时间填 null)\",\n"
                + "  \"prepaidCardName\": \"若涉及预付卡，识别出的卡名称(如：星巴克星礼卡、山姆会员卡、洗车卡，否则 null)\",\n"
                + "  \"description\": \"摘要说明或备注\",\n"
                + "  \"receiptItems\": [\n"
                + "    {\"itemName\": \"商品名称\", \"unitPrice\": 12.00, \"quantity\": 1, \"subtotal\": 12.00}\n"
                + "  ]\n"
                + "}\n\n"
                + "指定场景提示：" + requestedScene + "\n"
                + "当前基准时间：" + DateUtils.now().format(DATE_TIME_FORMATTER) + "\n"
                + "用户记账文本：\"\"\"" + rawText + "\"\"\"";

        JsonNode root = callAiForJson(prompt);
        if (root == null) {
            return false;
        }
        applyAiJsonToVo(root, vo);
        vo.setParseEngine("AI_DEEPSEEK");
        vo.setReasoning("AI 大模型深度语义解析成功");
        return true;
    }

    private JsonNode callAiForJson(String prompt) {
        AiAnalyzeReq aiReq = new AiAnalyzeReq();
        aiReq.setBizType("universal-finance-parse");
        aiReq.setContent(prompt);
        aiReq.setDepth(1);

        Result<AiAnalyzeResp> result = aiAnalyzeApi.chat(aiReq);
        if (result == null || result.getData() == null || StringUtils.isBlank(result.getData().getSummary())) {
            return null;
        }
        String summary = stripMarkdownFence(result.getData().getSummary().trim());
        try {
            JsonNode root = objectMapper.readTree(summary);
            return (root != null && root.isObject()) ? root : null;
        } catch (Exception e) {
            log.warn("Failed to parse AI JSON response: {}, raw: {}", e.getMessage(), summary);
            return null;
        }
    }

    private String stripMarkdownFence(String summary) {
        if (!summary.startsWith("```")) {
            return summary;
        }
        int firstBrace = summary.indexOf('{');
        int lastBrace = summary.lastIndexOf('}');
        return (firstBrace >= 0 && lastBrace > firstBrace)
                ? summary.substring(firstBrace, lastBrace + 1)
                : summary;
    }

    private void applyAiJsonToVo(JsonNode root, UniversalFinanceAiParseVo vo) {
        vo.setTargetScene(readText(root, "targetScene", vo.getTargetScene()));
        vo.setIncomeAndExpenses(readText(root, "incomeAndExpenses", vo.getIncomeAndExpenses()));
        if (root.hasNonNull("amount")) {
            vo.setAmount(new BigDecimal(root.get("amount").asText()));
        }
        vo.setName(readText(root, "name", vo.getName()));
        vo.setTypeCode(readText(root, "typeCode", vo.getTypeCode()));
        vo.setTypeName(readText(root, "typeName", vo.getTypeName()));
        vo.setFromSource(readText(root, "fromSource", vo.getFromSource()));
        vo.setFromSourceName(readText(root, "fromSourceName", vo.getFromSourceName()));
        vo.setInfoDate(readText(root, "infoDate", vo.getInfoDate()));
        vo.setPrepaidCardName(readText(root, "prepaidCardName", vo.getPrepaidCardName()));
        vo.setDescription(readText(root, "description", vo.getDescription()));
        if (root.has("receiptItems") && root.get("receiptItems").isArray()) {
            vo.setReceiptItems(parseReceiptItemsFromJson(root.get("receiptItems")));
        }
    }

    private String readText(JsonNode root, String field, String fallback) {
        return root.hasNonNull(field) ? root.get(field).asText().trim() : fallback;
    }

    private List<UniversalFinanceAiParseVo.ReceiptItemVo> parseReceiptItemsFromJson(JsonNode itemsNode) {
        List<UniversalFinanceAiParseVo.ReceiptItemVo> items = new ArrayList<>();
        for (JsonNode itemNode : itemsNode) {
            UniversalFinanceAiParseVo.ReceiptItemVo item = new UniversalFinanceAiParseVo.ReceiptItemVo();
            item.setItemName(readText(itemNode, "itemName", null));
            if (itemNode.hasNonNull("unitPrice")) {
                item.setUnitPrice(new BigDecimal(itemNode.get("unitPrice").asText()));
            }
            if (itemNode.hasNonNull("quantity")) {
                item.setQuantity(itemNode.get("quantity").asInt(1));
            }
            if (itemNode.hasNonNull("subtotal")) {
                item.setSubtotal(new BigDecimal(itemNode.get("subtotal").asText()));
            }
            items.add(item);
        }
        return items;
    }

    /**
     * 本地规则与正则抽取引擎 (100% 可用保底)
     */
    private void extractWithLocalRules(String rawText, String requestedScene, UniversalFinanceAiParseVo vo) {
        vo.setParseEngine(ENGINE_LOCAL_FALLBACK);

        String scene = detectScene(rawText, requestedScene);
        vo.setTargetScene(scene);

        boolean isIncome = isIncomeText(rawText);
        vo.setIncomeAndExpenses(isIncome ? "income" : DIR_EXPENSE);

        if (vo.getAmount() == null) {
            vo.setAmount(extractMaxAmount(rawText));
        }

        detectPaymentSource(rawText, vo);
        matchCategory(rawText, isIncome, vo);

        if (StringUtils.isBlank(vo.getName())) {
            vo.setName(extractName(rawText, vo.getTypeName()));
        }
        if (StringUtils.isBlank(vo.getInfoDate())) {
            vo.setInfoDate(extractDate(rawText));
        }
        if (SCENE_SHOP_RECEIPT.equals(scene) && (vo.getReceiptItems() == null || vo.getReceiptItems().isEmpty())) {
            List<UniversalFinanceAiParseVo.ReceiptItemVo> items = extractReceiptItems(rawText);
            if (!items.isEmpty()) {
                vo.setReceiptItems(items);
            }
        }

        vo.setReasoning("本地规则与正则引擎快速解析");
        vo.setDescription(rawText);
    }

    private String detectScene(String rawText, String requestedScene) {
        if (!SCENE_AUTO_DETECT.equals(requestedScene)) {
            return requestedScene;
        }
        if (rawText.contains("小票") || rawText.contains("收银") || rawText.contains("单价")
                || rawText.contains("数量") || rawText.contains("合计")) {
            return SCENE_SHOP_RECEIPT;
        }
        if (rawText.contains("卡") && (rawText.contains("充值") || rawText.contains("余额")
                || rawText.contains("刷卡") || rawText.contains("扣款"))) {
            return SCENE_PREPAID_CARD;
        }
        return SCENE_DAILY_EXPENSE;
    }

    private boolean isIncomeText(String rawText) {
        return rawText.contains("收入") || rawText.contains("到账") || rawText.contains("入账")
                || rawText.contains("工资") || rawText.contains("奖金") || rawText.contains("利息")
                || rawText.contains("分红") || rawText.contains("收益") || rawText.contains("报销款");
    }

    private BigDecimal extractMaxAmount(String rawText) {
        Matcher m = AMOUNT_PATTERN.matcher(rawText);
        BigDecimal maxAmount = null;
        while (m.find()) {
            try {
                BigDecimal val = new BigDecimal(m.group());
                if (maxAmount == null || val.compareTo(maxAmount) > 0) {
                    maxAmount = val;
                }
            } catch (Exception e) {
                log.debug("Ignore invalid amount '{}': {}", m.group(), e.getMessage());
            }
        }
        return maxAmount != null ? maxAmount : BigDecimal.ZERO;
    }

    private void detectPaymentSource(String rawText, UniversalFinanceAiParseVo vo) {
        LabelRule matched = matchFirstRule(rawText, PAYMENT_SOURCE_RULES);
        if (matched != null) {
            vo.setFromSource(matched.code());
            vo.setFromSourceName(matched.name());
        } else {
            vo.setFromSource("wx");
            vo.setFromSourceName("微信");
        }
    }

    private void matchCategory(String text, boolean isIncome, UniversalFinanceAiParseVo vo) {
        List<LabelRule> rules = isIncome ? INCOME_CATEGORY_RULES : EXPENSE_CATEGORY_RULES;
        LabelRule matched = matchFirstRule(text, rules);
        if (matched != null) {
            vo.setTypeCode(matched.code());
            vo.setTypeName(matched.name());
        } else if (isIncome) {
            vo.setTypeCode("other_income");
            vo.setTypeName("其他收入");
        } else {
            vo.setTypeCode("other");
            vo.setTypeName("其他开支");
        }
    }

    private LabelRule matchFirstRule(String text, List<LabelRule> rules) {
        for (LabelRule rule : rules) {
            if (rule.matches(text)) {
                return rule;
            }
        }
        return null;
    }

    private String extractName(String text, String defaultTypeName) {
        String clean = text.replaceAll("(?:[¥￥$]|RMB|rmb|\\d+(?:\\.\\d{1,2})?|元|块)", "")
                .replaceAll("(微信|支付宝|现金|银行卡|支付|刷卡|付了|花了|充值|消费|昨天|今天|前天|中午|早上|晚上)", "")
                .trim();
        if (clean.length() >= 2 && clean.length() <= 20) {
            return clean;
        }
        return StringUtils.isNotBlank(defaultTypeName) ? defaultTypeName : "日常支出";
    }

    private String extractDate(String text) {
        LocalDateTime now = DateUtils.now();
        if (text.contains("前天")) {
            now = now.minusDays(2);
        } else if (text.contains("昨天")) {
            now = now.minusDays(1);
        } else if (text.contains("大前天")) {
            now = now.minusDays(3);
        }
        return now.format(DATE_TIME_FORMATTER);
    }

    private List<UniversalFinanceAiParseVo.ReceiptItemVo> extractReceiptItems(String text) {
        List<UniversalFinanceAiParseVo.ReceiptItemVo> list = new ArrayList<>();
        for (String line : text.split("\\r?\\n")) {
            UniversalFinanceAiParseVo.ReceiptItemVo item = parseReceiptLine(line.trim());
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    private UniversalFinanceAiParseVo.ReceiptItemVo parseReceiptLine(String trimmed) {
        if (trimmed.isEmpty()) {
            return null;
        }
        String[] tokens = trimmed.split("\\s+");
        if (tokens.length < 2) {
            return null;
        }
        String priceToken = stripCurrencySymbol(tokens[tokens.length - 1]);
        if (!AMOUNT_PATTERN.matcher(priceToken).matches()) {
            return null;
        }

        int qty = 1;
        int nameEnd = tokens.length - 1;
        if (tokens.length >= 3) {
            Matcher qtyMatcher = QUANTITY_PATTERN.matcher(tokens[tokens.length - 2]);
            if (qtyMatcher.matches()) {
                qty = Integer.parseInt(qtyMatcher.group(1));
                nameEnd = tokens.length - 2;
            }
        }

        String name = String.join(" ", java.util.Arrays.copyOfRange(tokens, 0, nameEnd)).trim();
        if (name.length() < 2 || name.length() > 20) {
            return null;
        }
        BigDecimal price = new BigDecimal(priceToken);
        return UniversalFinanceAiParseVo.ReceiptItemVo.builder()
                .itemName(name)
                .quantity(qty)
                .unitPrice(price)
                .subtotal(price.multiply(new BigDecimal(qty)))
                .build();
    }

    private String stripCurrencySymbol(String token) {
        if (token.startsWith("¥") || token.startsWith("￥")) {
            return token.substring(1);
        }
        return token;
    }

    private void fillBelongToAndUser(UniversalFinanceAiParseReq req, UniversalFinanceAiParseVo vo) {
        Long belongTo = req != null ? req.getBelongTo() : null;
        if (belongTo == null && userUtils != null) {
            TUserVo loginUser = userUtils.getLoginUser();
            if (loginUser != null) {
                belongTo = loginUser.getId();
                vo.setBelongToName(StringUtils.isNotBlank(loginUser.getNickName()) ? loginUser.getNickName() : loginUser.getUsername());
            }
        }
        vo.setBelongTo(belongTo);
    }

    private void matchPrepaidCardIfApplicable(String text, UniversalFinanceAiParseVo vo) {
        if (prepaidCardInfoTMapper == null) {
            return;
        }
        try {
            Long userId = vo.getBelongTo();
            LambdaQueryWrapper<PrepaidCardInfoT> wrapper = new LambdaQueryWrapper<>();
            if (userId != null) {
                wrapper.eq(PrepaidCardInfoT::getUserId, userId);
            }
            wrapper.eq(PrepaidCardInfoT::getCardStatus, "正常");
            List<PrepaidCardInfoT> cards = prepaidCardInfoTMapper.selectList(wrapper);
            if (cards == null || cards.isEmpty()) {
                return;
            }

            for (PrepaidCardInfoT card : cards) {
                if (StringUtils.isNotBlank(card.getCardName()) && text.contains(card.getCardName())) {
                    vo.setPrepaidCardId(card.getCardId());
                    vo.setPrepaidCardName(card.getCardName());
                    vo.setPrepaidCardBalance(card.getCurrentBalance());
                    vo.setTargetScene(SCENE_PREPAID_CARD);
                    vo.setFromSource(SOURCE_PREPAID_CARD);
                    vo.setFromSourceName(SOURCE_PREPAID_CARD_NAME);
                    break;
                }
            }
        } catch (Exception e) {
            log.warn("Match prepaid card failed: {}", e.getMessage());
        }
    }

    private UniversalFinanceAiParseVo buildDefaultVo(UniversalFinanceAiParseReq req) {
        UniversalFinanceAiParseVo vo = new UniversalFinanceAiParseVo();
        vo.setTargetScene(SCENE_DAILY_EXPENSE);
        vo.setIncomeAndExpenses(DIR_EXPENSE);
        vo.setAmount(BigDecimal.ZERO);
        vo.setName("日常开销");
        vo.setTypeCode("other");
        vo.setTypeName("其他开支");
        vo.setFromSource("wx");
        vo.setFromSourceName("微信");
        vo.setInfoDate(DateUtils.now().format(DATE_TIME_FORMATTER));
        vo.setParseEngine(ENGINE_LOCAL_FALLBACK);
        vo.setReasoning("输入为空，已赋予默认初始化结构");
        fillBelongToAndUser(req, vo);
        return vo;
    }
}
