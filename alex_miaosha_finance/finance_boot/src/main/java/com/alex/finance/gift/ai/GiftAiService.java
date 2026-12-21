package com.alex.finance.gift.ai;

import com.alex.common.utils.date.DateUtils;
import com.alex.api.ai.api.AiAnalyzeApi;
import com.alex.api.ai.vo.AiAnalyzeReq;
import com.alex.api.ai.vo.AiAnalyzeResp;
import com.alex.api.finance.gift.event.vo.GiftEventTypeItemVo;
import com.alex.api.finance.gift.event.vo.GiftRecordRecommendAmountVo;
import com.alex.api.finance.gift.person.vo.GiftPersonRelationItemVo;
import com.alex.api.finance.gift.record.query.GiftRecordAiParseReq;
import com.alex.api.finance.gift.record.vo.GiftRecordAiParseVo;
import com.alex.api.user.userInfo.vo.TUserVo;
import com.alex.base.common.Result;
import com.alex.finance.gift.eventoption.entity.GiftEventTypeOption;
import com.alex.finance.gift.eventoption.mapper.GiftEventTypeOptionMapper;
import com.alex.finance.gift.person.entity.GiftPersonInfo;
import com.alex.finance.gift.person.mapper.GiftPersonInfoMapper;
import com.alex.finance.gift.personoption.entity.GiftPersonRelationOption;
import com.alex.finance.gift.personoption.mapper.GiftPersonRelationOptionMapper;
import com.alex.finance.gift.record.entity.GiftRecordInfo;
import com.alex.finance.gift.record.mapper.GiftRecordInfoMapper;
import com.alex.finance.gift.support.GiftDataScopeSupport;
import com.alex.finance.gift.support.GiftEventTypePresetSupport;
import com.alex.finance.gift.support.GiftRecordConstants;
import com.alex.finance.gift.support.GiftRelationPresetSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 礼尚往来 AI 智能助手服务：
 * 1. 自然语言快速记账智能解析与数据库实体匹配
 * 2. 礼金智能推荐（人情理由推理 + 场景化贺词/祝福语生成）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GiftAiService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateUtils.FORMATTER_YYYY_MM_DD_HH_MM_SS;
    private static final String OTHER_CODE = "OTHER";
    private static final String OTHER_LABEL = "其他";

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:元|块|RMB|rmb)?");
    private static final Pattern PERSON_GIVE_PATTERN = Pattern
            .compile("(?:随礼给|随给|包给|随了|送给|给)\\s*([\\u4e00-\\u9fa5a-zA-Z0-9]{2,12})");
    private static final Pattern PERSON_RECEIVE_PATTERN = Pattern
            .compile("(?:收到|收了|来自)\\s*([\\u4e00-\\u9fa5a-zA-Z0-9]{2,12})");
    private static final Pattern PERSON_EVENT_PATTERN = Pattern
            .compile("([\\u4e00-\\u9fa5a-zA-Z0-9]{2,5}?)(?:结婚|大婚|喜宴|满月|生子|乔迁|搬家|做寿|生日|过寿|考上|升学)");
    private static final List<String> PERSON_STOP_WORDS = List.of(
            "给的", "送的", "随的", "包的", "的", "结婚", "大婚", "喜宴",
            "满月", "生子", "乔迁", "搬家", "做寿", "生日", "过寿", "考上", "升学", "红包", "礼金");

    private record KeywordRule(String value, String... keywords) {
        boolean matches(String text) {
            for (String kw : keywords) {
                if (text.contains(kw)) {
                    return true;
                }
            }
            return false;
        }
    }

    private record PersonHistory(
            String personName,
            String relationLabel,
            BigDecimal lastAmount,
            BigDecimal totalGiven,
            BigDecimal totalReceived) {
    }

    private static final List<KeywordRule> EVENT_TYPE_RULES = List.of(
            new KeywordRule("婚礼", "婚", "喜酒", "结婚"),
            new KeywordRule("乔迁", "乔迁", "搬家", "入宅"),
            new KeywordRule("满月", "满月", "生子", "百天", "百日"),
            new KeywordRule("升学", "升学", "高考", "大学"),
            new KeywordRule("寿宴", "寿", "生日", "做寿", "庆生"),
            new KeywordRule("春节", "春节", "拜年", "压岁钱", "过年"),
            new KeywordRule("中秋", "中秋"),
            new KeywordRule("端午", "端午"),
            new KeywordRule("白事", "白事", "丧事", "吊唁"),
            new KeywordRule("感谢", "谢", "感谢"),
            new KeywordRule("拜访", "看望", "拜访"));

    private static final List<KeywordRule> RELATION_RULES = List.of(
            new KeywordRule("朋友", "发小", "闺蜜", "死党", "同学", "朋友", "同窗", "战友"),
            new KeywordRule("同事", "同事", "领导", "老板", "客户"),
            new KeywordRule("邻里", "邻居", "街坊"),
            new KeywordRule("亲属", "叔", "舅", "姨", "姑", "伯", "堂", "表", "亲戚", "长辈", "父母", "兄", "弟", "姐", "妹"));

    private static final List<KeywordRule> GREETING_RULES = List.of(
            new KeywordRule("良辰吉日，燕尔新婚！祝二位永结同心，百年好合，携手共赴幸福人生！", "WEDDING", "婚礼", "结婚"),
            new KeywordRule("喜得贵子/千金，阖家欢乐！愿宝宝健康茁壮成长，一生平安顺遂！", "BIRTH", "满月", "百日"),
            new KeywordRule("乔迁大吉，喜迁新居！愿华厦开新，福地呈祥，日子红红火火蒸蒸日上！", "HOUSEWARMING", "乔迁", "搬家"),
            new KeywordRule("金榜题名，前程似锦！祝学业有成，大展宏图，在新的征程扬帆远航！", "EDUCATION", "升学", "高考"),
            new KeywordRule("松柏常青，福寿安康！愿岁岁常欢愉，年年皆胜意，福如东海长流水！", "BIRTHDAY", "寿宴", "生日"),
            new KeywordRule("新春大吉，万事如意！祝阖家幸福，福暖四季，岁岁平安！", "FESTIVAL_SPRING", "春节", "过年"),
            new KeywordRule("沉痛悼念，节哀顺变。望保重身体，逝者安息。", "FUNERAL", "白事", "丧事"));

    private final AiAnalyzeApi aiAnalyzeApi;

    private final GiftPersonInfoMapper giftPersonInfoMapper;

    private final GiftPersonRelationOptionMapper giftPersonRelationOptionMapper;

    private final GiftEventTypeOptionMapper giftEventTypeOptionMapper;

    private final GiftRecordInfoMapper giftRecordInfoMapper;

    private final GiftEventTypePresetSupport giftEventTypePresetSupport;

    private final GiftRelationPresetSupport giftRelationPresetSupport;

    private final GiftDataScopeSupport giftDataScopeSupport;

    private final ObjectMapper objectMapper;

    /**
     * 自然语言记账智能解析
     */
    public GiftRecordAiParseVo parseQuickLedger(GiftRecordAiParseReq req) {
        if (req == null || !StringUtils.hasText(req.getContent())) {
            return new GiftRecordAiParseVo();
        }

        String rawText = req.getContent().trim();
        GiftRecordAiParseVo vo = new GiftRecordAiParseVo().setRawText(rawText);

        // 1. 调用 AI 进行结构化语义抽取
        boolean aiParsed = false;
        try {
            aiParsed = extractWithAi(rawText, vo);
        } catch (Exception e) {
            log.warn("AI parse quick ledger failed, fallback to local rule parser: {}", e.getMessage());
        }

        // 2. 若 AI 抽取失败或未获得关键信息，走本地规则与正则抽取保底
        if (!aiParsed || !StringUtils.hasText(vo.getPersonName()) || vo.getAmount() == null) {
            extractWithRegexRules(rawText, vo);
        }

        // 3. 关联数据库实体匹配（亲友库、关系词典、事由词典）
        matchDatabaseEntities(vo);

        // 4. 默认时间与方向兜底
        if (vo.getPayTime() == null) {
            vo.setPayTime(DateUtils.now());
        }
        if (!StringUtils.hasText(vo.getDirection())) {
            vo.setDirection(GiftRecordConstants.DIRECTION_GIVE);
        }

        return vo;
    }

    /**
     * AI 调用抽取结构化记账字段
     */
    private boolean extractWithAi(String rawText, GiftRecordAiParseVo vo) {
        String prompt = "你是一个中国传统人情往来记账助手。请分析用户的自然语言记账描述，提取记账要素并返回纯 JSON 对象（不要使用任何 Markdown 代码块，不要包含 ```json 标签，直接返回 { 开头 } 结尾的 JSON 字符串）。\n"
                + "JSON 字段规范：\n"
                + "{\n"
                + "  \"personName\": \"亲友姓名或称谓（如：张三、李叔叔、王晓峰）\",\n"
                + "  \"relationName\": \"关系称呼（如：朋友、同事、同学、长辈、发小、亲属）\",\n"
                + "  \"direction\": \"流水方向：GIVE（送出/随礼）、RECEIVE（收到礼金）、RETURN（回礼）\",\n"
                + "  \"amount\": 数字金额（如 500、1000.00，纯数字无单位）,\n"
                + "  \"eventTypeName\": \"事由类型（如：婚礼、乔迁、满月、寿宴、升学、春节、白事、拜访）\",\n"
                + "  \"payTime\": \"记账时间（格式 yyyy-MM-dd HH:mm:ss，未指明请填 null）\",\n"
                + "  \"location\": \"地点或酒楼（未提及填 null）\",\n"
                + "  \"remark\": \"补充信息或祝福语（未提及填 null）\"\n"
                + "}\n\n"
                + "用户记账文本：\"" + rawText + "\"";

        JsonNode root = callAiForJson("gift-ledger-parse", prompt, "AI JSON response");
        if (root == null) {
            return false;
        }

        vo.setPersonName(readText(root, "personName", vo.getPersonName()));
        vo.setRelationName(readText(root, "relationName", vo.getRelationName()));
        String dir = readText(root, "direction", null);
        if (dir != null && GiftRecordConstants.isValidDirection(dir.toUpperCase())) {
            vo.setDirection(dir.toUpperCase());
        }
        if (root.hasNonNull("amount")) {
            vo.setAmount(new BigDecimal(root.get("amount").asText()));
        }
        vo.setEventTypeName(readText(root, "eventTypeName", vo.getEventTypeName()));
        vo.setLocation(readText(root, "location", vo.getLocation()));
        vo.setRemark(readText(root, "remark", vo.getRemark()));
        String timeStr = readText(root, "payTime", null);
        if (timeStr != null) {
            vo.setPayTime(parsePayTime(timeStr));
        }
        return true;
    }

    private JsonNode callAiForJson(String bizType, String prompt, String scene) {
        AiAnalyzeReq req = new AiAnalyzeReq();
        req.setBizType(bizType);
        req.setContent(prompt);
        req.setDepth(1);

        Result<AiAnalyzeResp> result = aiAnalyzeApi.chat(req);
        if (result == null || result.getData() == null || !StringUtils.hasText(result.getData().getSummary())) {
            return null;
        }
        String summary = stripMarkdownFence(result.getData().getSummary().trim());
        try {
            JsonNode root = objectMapper.readTree(summary);
            return (root != null && root.isObject()) ? root : null;
        } catch (Exception e) {
            log.warn("Failed to parse {}: {}, raw: {}", scene, e.getMessage(), summary);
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

    private String readText(JsonNode root, String field, String fallback) {
        return root.hasNonNull(field) ? root.get(field).asText().trim() : fallback;
    }

    private LocalDateTime parsePayTime(String timeStr) {
        try {
            return LocalDateTime.parse(timeStr, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            log.debug("Ignore unparseable AI payTime '{}': {}", timeStr, e.getMessage());
            return null;
        }
    }

    /**
     * 本地正则与规则提取兜底
     */
    private void extractWithRegexRules(String text, GiftRecordAiParseVo vo) {
        resolveDirection(text, vo);
        resolveAmount(text, vo);
        resolveEventType(text, vo);
        resolveRelation(text, vo);
        resolvePersonName(text, vo);
    }

    private void resolveDirection(String text, GiftRecordAiParseVo vo) {
        if (StringUtils.hasText(vo.getDirection())) {
            return;
        }
        if (text.contains("收礼") || text.contains("收到") || text.contains("收了")
                || text.contains("给了我") || text.contains("塞给我") || text.contains("随礼给我")) {
            vo.setDirection(GiftRecordConstants.DIRECTION_RECEIVE);
        } else if (text.contains("回礼") || text.contains("还礼") || text.contains("回赠")) {
            vo.setDirection(GiftRecordConstants.DIRECTION_RETURN);
        } else {
            vo.setDirection(GiftRecordConstants.DIRECTION_GIVE);
        }
    }

    private void resolveAmount(String text, GiftRecordAiParseVo vo) {
        if (vo.getAmount() != null) {
            return;
        }
        Matcher m = AMOUNT_PATTERN.matcher(text);
        if (m.find()) {
            try {
                vo.setAmount(new BigDecimal(m.group(1)));
            } catch (Exception e) {
                log.debug("Ignore invalid matched amount '{}': {}", m.group(1), e.getMessage());
            }
        }
    }

    private void resolveEventType(String text, GiftRecordAiParseVo vo) {
        if (!StringUtils.hasText(vo.getEventTypeName())) {
            vo.setEventTypeName(matchFirstRule(text, EVENT_TYPE_RULES, OTHER_LABEL));
        }
    }

    private void resolveRelation(String text, GiftRecordAiParseVo vo) {
        if (!StringUtils.hasText(vo.getRelationName())) {
            vo.setRelationName(matchFirstRule(text, RELATION_RULES, null));
        }
    }

    private String matchFirstRule(String text, List<KeywordRule> rules, String defaultValue) {
        for (KeywordRule rule : rules) {
            if (rule.matches(text)) {
                return rule.value();
            }
        }
        return defaultValue;
    }

    private void resolvePersonName(String text, GiftRecordAiParseVo vo) {
        if (StringUtils.hasText(vo.getPersonName())) {
            return;
        }
        Pattern pattern = GiftRecordConstants.DIRECTION_RECEIVE.equals(vo.getDirection())
                ? PERSON_RECEIVE_PATTERN
                : PERSON_GIVE_PATTERN;
        Matcher m = pattern.matcher(text);
        if (m.find()) {
            String name = trimPersonStopWords(m.group(1));
            if (StringUtils.hasText(name)) {
                vo.setPersonName(name);
                return;
            }
        }
        Matcher mEvent = PERSON_EVENT_PATTERN.matcher(text);
        if (mEvent.find()) {
            vo.setPersonName(mEvent.group(1).trim());
        }
    }

    private String trimPersonStopWords(String candidate) {
        int cut = candidate.length();
        for (String stop : PERSON_STOP_WORDS) {
            int idx = candidate.indexOf(stop);
            if (idx >= 2 && idx < cut) {
                cut = idx;
            }
        }
        String trimmed = candidate.substring(0, Math.min(cut, 5)).trim();
        return trimmed.length() >= 2 ? trimmed : null;
    }

    /**
     * 关联系统数据库实体（匹配联系人、关系标签、事由类型）
     */
    private void matchDatabaseEntities(GiftRecordAiParseVo vo) {
        TUserVo loginUser = giftDataScopeSupport.requireLoginUser();
        Long orgId = giftDataScopeSupport.loginOrgId(loginUser);

        matchPerson(vo, orgId);
        matchRelationType(vo, orgId);
        matchEventType(vo, orgId);
    }

    private void matchPerson(GiftRecordAiParseVo vo, Long orgId) {
        if (!StringUtils.hasText(vo.getPersonName())) {
            vo.setIsNewPerson(false);
            return;
        }
        GiftPersonInfo matchedPerson = findMatchedPerson(vo.getPersonName(), orgId);
        if (matchedPerson == null) {
            vo.setPersonId(null);
            vo.setIsNewPerson(true);
            return;
        }
        vo.setPersonId(matchedPerson.getId());
        vo.setIsNewPerson(false);
        if (!StringUtils.hasText(vo.getRelationType()) && StringUtils.hasText(matchedPerson.getRelationType())) {
            vo.setRelationType(matchedPerson.getRelationType());
        }
    }

    private GiftPersonInfo findMatchedPerson(String personName, Long orgId) {
        List<GiftPersonInfo> personList = giftPersonInfoMapper.selectList(new LambdaQueryWrapper<GiftPersonInfo>()
                .eq(GiftPersonInfo::getIsDelete, 0)
                .eq(orgId != null, GiftPersonInfo::getOrgId, orgId)
                .isNull(orgId == null, GiftPersonInfo::getOrgId));
        if (personList == null || personList.isEmpty()) {
            return null;
        }
        for (GiftPersonInfo p : personList) {
            if (personName.equalsIgnoreCase(p.getPersonName())) {
                return p;
            }
        }
        for (GiftPersonInfo p : personList) {
            if (StringUtils.hasText(p.getPersonName())
                    && (p.getPersonName().contains(personName) || personName.contains(p.getPersonName()))) {
                return p;
            }
        }
        return null;
    }

    private void matchRelationType(GiftRecordAiParseVo vo, Long orgId) {
        String relationSearch = StringUtils.hasText(vo.getRelationName()) ? vo.getRelationName() : vo.getRelationType();
        if (!StringUtils.hasText(relationSearch)) {
            vo.setRelationType(OTHER_CODE);
            vo.setRelationName(OTHER_LABEL);
            return;
        }

        List<GiftPersonRelationOption> options = giftPersonRelationOptionMapper
                .selectList(new LambdaQueryWrapper<GiftPersonRelationOption>()
                        .eq(GiftPersonRelationOption::getIsDelete, 0)
                        .and(w -> w.eq(GiftPersonRelationOption::getUserId, 0L)
                                .or(orgId != null, ow -> ow.eq(GiftPersonRelationOption::getOrgId, orgId))));

        if (options != null) {
            for (GiftPersonRelationOption opt : options) {
                if (relationSearch.equalsIgnoreCase(opt.getRelationLabel())
                        || relationSearch.equalsIgnoreCase(opt.getRelationCode())) {
                    vo.setRelationType(opt.getRelationCode());
                    vo.setRelationName(opt.getRelationLabel());
                    return;
                }
            }
        }

        for (GiftPersonRelationItemVo item : giftRelationPresetSupport.listSystemPresets()) {
            if (relationSearch.equalsIgnoreCase(item.getName())) {
                vo.setRelationType(item.getName());
                vo.setRelationName(item.getName());
                return;
            }
        }

        vo.setRelationType(OTHER_CODE);
        vo.setRelationName(StringUtils.hasText(vo.getRelationName()) ? vo.getRelationName() : OTHER_LABEL);
    }

    private void matchEventType(GiftRecordAiParseVo vo, Long orgId) {
        String eventSearch = StringUtils.hasText(vo.getEventTypeName()) ? vo.getEventTypeName() : vo.getEventType();
        if (!StringUtils.hasText(eventSearch)) {
            vo.setEventType(OTHER_CODE);
            vo.setEventTypeName(OTHER_LABEL);
            return;
        }

        List<GiftEventTypeOption> options = giftEventTypeOptionMapper
                .selectList(new LambdaQueryWrapper<GiftEventTypeOption>()
                        .eq(GiftEventTypeOption::getIsDelete, 0)
                        .and(w -> w.eq(GiftEventTypeOption::getUserId, 0L)
                                .or(orgId != null, ow -> ow.eq(GiftEventTypeOption::getOrgId, orgId))));

        if (options != null) {
            for (GiftEventTypeOption opt : options) {
                if (matchesEvent(eventSearch, opt.getEventLabel(), opt.getEventCode())) {
                    vo.setEventType(opt.getEventCode());
                    vo.setEventTypeName(opt.getEventLabel());
                    return;
                }
            }
        }

        for (GiftEventTypeItemVo item : giftEventTypePresetSupport.listSystemPresets()) {
            if (matchesEvent(eventSearch, item.getName(), item.getEventCode())) {
                vo.setEventType(item.getEventCode());
                vo.setEventTypeName(item.getName());
                return;
            }
        }

        vo.setEventType(OTHER_CODE);
        vo.setEventTypeName(StringUtils.hasText(vo.getEventTypeName()) ? vo.getEventTypeName() : OTHER_LABEL);
    }

    private boolean matchesEvent(String eventSearch, String label, String code) {
        return eventSearch.equalsIgnoreCase(label)
                || eventSearch.equalsIgnoreCase(code)
                || (StringUtils.hasText(label) && eventSearch.contains(label));
    }

    /**
     * 智能礼金推荐增强：AI 人情理由推理与场景化贺词/祝福语生成
     */
    public void enrichRecommendWithAi(GiftRecordRecommendAmountVo vo, Long personId, String eventType,
            String direction) {
        PersonHistory history = loadPersonHistory(personId);

        boolean aiSuccess = false;
        try {
            aiSuccess = generateAiRecommendation(vo, history, eventType, direction);
        } catch (Exception e) {
            log.warn("AI recommendation enrichment failed, using rule fallback: {}", e.getMessage());
        }

        if (!aiSuccess || !StringUtils.hasText(vo.getAiReasoning())) {
            fallbackRecommendation(vo, history.personName(), eventType, direction, history.lastAmount());
        }
    }

    private PersonHistory loadPersonHistory(Long personId) {
        String personName = "该亲友";
        String relationLabel = "亲友";
        BigDecimal lastAmount = null;
        BigDecimal totalGiven = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;

        if (personId == null) {
            return new PersonHistory(personName, relationLabel, null, totalGiven, totalReceived);
        }

        GiftPersonInfo person = giftPersonInfoMapper.selectById(personId);
        if (person != null) {
            personName = person.getPersonName();
            if (StringUtils.hasText(person.getRelationType())) {
                relationLabel = person.getRelationType();
            }
        }

        List<GiftRecordInfo> records = giftRecordInfoMapper.selectList(new LambdaQueryWrapper<GiftRecordInfo>()
                .eq(GiftRecordInfo::getIsDelete, 0)
                .and(w -> w.eq(GiftRecordInfo::getGiverPersonId, personId).or().eq(GiftRecordInfo::getReceiverPersonId,
                        personId))
                .orderByDesc(GiftRecordInfo::getPayTime));

        if (records != null && !records.isEmpty()) {
            lastAmount = records.get(0).getAmount();
            for (GiftRecordInfo r : records) {
                if (r.getAmount() == null) {
                    continue;
                }
                if (GiftRecordConstants.DIRECTION_RECEIVE.equalsIgnoreCase(r.getDirection())
                        || personId.equals(r.getGiverPersonId())) {
                    totalReceived = totalReceived.add(r.getAmount());
                } else {
                    totalGiven = totalGiven.add(r.getAmount());
                }
            }
        }
        return new PersonHistory(personName, relationLabel, lastAmount, totalGiven, totalReceived);
    }

    private boolean generateAiRecommendation(GiftRecordRecommendAmountVo vo, PersonHistory history,
            String eventType, String direction) {
        String prompt = "你是一位精通中国人情世故与传统礼尚往来文化的礼金顾问。请根据以下往来信息，给出随礼/回礼的推荐理由与一条得体温暖的贺词祝福语。\n"
                + "【往来背景】\n"
                + "- 对方姓名/称谓：" + history.personName() + " (" + history.relationLabel() + ")\n"
                + "- 当前事由：" + (StringUtils.hasText(eventType) ? eventType : "礼尚往来") + "\n"
                + "- 往来方向：" + (GiftRecordConstants.DIRECTION_RETURN.equalsIgnoreCase(direction) ? "回礼" : "随礼/送礼") + "\n"
                + "- 往期最近一次金额：" + (history.lastAmount() != null ? history.lastAmount() + "元" : "暂无") + "\n"
                + "- 历史累计收礼：" + history.totalReceived() + "元，历史累计随礼：" + history.totalGiven() + "元\n"
                + "- 系统基准推荐金额：" + vo.getDefaultAmount() + "元，参考档位：" + vo.getRecommendations() + "\n\n"
                + "请返回纯 JSON 格式（不要使用 Markdown 代码块，不要包含 ```json 标签，直接以 { 开头）：\n"
                + "{\n"
                + "  \"aiReasoning\": \"精炼的礼金推荐理由（100字以内，结合人情世故、往来对等、吉利数字如6/8或双数展开说明）\",\n"
                + "  \"aiGreetingTip\": \"贴合该事由与关系的得体贺词/祝福语（30~60字）\"\n"
                + "}";

        JsonNode root = callAiForJson("gift-recommend", prompt, "AI recommendation JSON");
        if (root == null) {
            return false;
        }
        vo.setAiReasoning(readText(root, "aiReasoning", vo.getAiReasoning()));
        vo.setAiGreetingTip(readText(root, "aiGreetingTip", vo.getAiGreetingTip()));
        return true;
    }

    private void fallbackRecommendation(GiftRecordRecommendAmountVo vo, String personName,
            String eventType, String direction, BigDecimal lastAmount) {
        String eventLabel = eventType != null ? eventType : "礼尚往来";
        String reasoning;
        if (GiftRecordConstants.DIRECTION_RETURN.equalsIgnoreCase(direction) && lastAmount != null
                && lastAmount.compareTo(BigDecimal.ZERO) > 0) {
            reasoning = String.format("按传统人情礼尚往来原则，对方往期曾随礼 %s 元。回礼讲究往来平衡、略有添彩，建议持平或适度上浮（如 +100~200元），兼顾通胀与长久情谊。",
                    lastAmount.toPlainString());
        } else if (lastAmount != null && lastAmount.compareTo(BigDecimal.ZERO) > 0) {
            reasoning = String.format("参考与【%s】往期随礼金额 %s 元及当前【%s】事由的普遍档位，推荐选用吉利双数档位，既合乎礼数，亦显亲厚。", personName,
                    lastAmount.toPlainString(), eventLabel);
        } else {
            reasoning = String.format("基于【%s】事由的历史平均礼金与标准推荐档位，选用吉利整数，兼顾人情礼节与当代社交交往习惯。", eventLabel);
        }
        vo.setAiReasoning(reasoning);

        String upperEvent = eventType != null ? eventType.toUpperCase() : "";
        vo.setAiGreetingTip(matchFirstRule(upperEvent, GREETING_RULES, "礼轻情意重，往来见真情。祝平安喜乐，万事顺意！"));
    }
}
