# 小票比价（receiptCompare）模块测试 Checklist

> **关联项目**：`alex_miaosha_finance`（后端）+ `alex_miaosha_ai`（视觉识别）+ `alex_miaosha_front`（PC）+ `alex_miaosha_mobile`（移动端）
> **关联文档**：根目录 `TESTING_STANDARD.md`；需求与方案见 `E:/data/muse/muse_data/receipt-price-compare-plan.md`
> **基于代码版本**：分支 `feature-market-receipt`（2026-12-31）
> **最后更新**：2026-12-31

---

## 0. 元信息

| 项 | 内容 |
| --- | --- |
| 模块名 | receiptCompare（小票比价与超市购物卡） |
| 后端代码路径 | `alex_miaosha_finance/finance_boot/src/main/java/com/alex/finance/receiptCompare/` |
| 后端 VO 路径 | `alex_miaosha_finance/finance_api/src/main/java/com/alex/api/finance/receiptCompare/` |
| AI 代码路径 | `alex_miaosha_ai/ai_api` + `ai_boot`（`AiAnalyzeReq.images` / `AiAnalyzeResp.rawContent` / 多模态 content part） |
| PC 代码路径 | `alex_miaosha_front/src/views/selfFinance/receiptCompare/` |
| 移动端代码路径 | `alex_miaosha_mobile/src/views/selfFinance/receiptCompare/` |
| 后端 API 前缀 | `/receipt`、`/receipt-item`、`/receipt-product`、`/receipt-market-card` |
| 数据库表 | `alex_finance`：`receipt_market_card_info_t`、`receipt_market_card_txn_info_t`、`receipt_product_info_t`、`receipt_product_alias_info_t`、`receipt_info_t`、`receipt_item_info_t` |
| RBAC | `03-alex_user.sql`：菜单 `receiptCompare`；权限 `selfFinance:receiptCompare:{view,upload,edit,delete,card}` |
| SQL 入口 | `deploy/sql/init/04-alex_finance.sql`、`03-alex_user.sql`；现网增量 `deploy/sql/migrate/20261231_receipt_compare.sql` |

---

## 1. 输入字段边界（七点法）

| 字段 | 类型 | 必填 | 七点法边界（null / 空 / 负数 / 零 / 极大 / 非法格式 / 重复） | 期望行为 |
| --- | --- | --- | --- | --- |
| `file` | MultipartFile | 是 | null、空文件、>10MB、非图片、超长边 >12000px、正常 JPG/PNG、同图重复 | 拒绝空/超大/非图片；计算 SHA-256；同图命中已有小票返回 `duplicate=true` |
| `receiptType` | enum | 否 | null→PAPER、`PAPER/ELEC/TAKEOUT/PRICE_TAG`、小写 `price_tag`、未知值 | 白名单转换，未知值报参数错误 |
| `marketCardId` | Long→String | 否 | null、不存在、其他用户卡、本用户卡、现金超市卡 | 仅本用户可见卡可绑定；跨用户拒绝 |
| `imageHash` | varchar(64) | 是 | SHA-256 64 位小写；逻辑删除时追加 `_del_<id>` | `(user_id, image_hash)` 唯一；删除后同图可重传 |
| `unitPrice` | decimal(12,2) | 否 | null、0、负数、极大、缺失单价但给 amount | 负数拒绝；缺失时由 `amount / quantity` 反推（HALF_UP） |
| `quantity` | decimal(10,3) | 是 | null→1、0、负数、称重小数 1.500、极大 | `<=0` 拒绝，支持 3 位小数 |
| `discount` | decimal(12,2) | 否 | null→0、负数、等于 amount、大于 amount | 负数或 `discount > amount` 拒绝 |
| `amount` / `actualAmount` | decimal(12,2) | 后端回填 | AI 传值、缺失、与 `unitPrice×quantity` 不符 | `amount` 以小票折前金额为准，`actualAmount = amount - discount` 由后端统一计算，禁止 AI/前端直填 |
| `totalAmount` / `orderDiscount` / `payAmount` | decimal(12,2) | 后端回填 | null、0、整单满减、超出容差 0.05 | `totalAmount = Σitems.amount`；校验式 `Σactual − orderDiscount ≈ payAmount`（容差 0.05） |
| `payWay` / `payWaySource` | enum | 否 | OCR 给值、null、非法值 | 有卡超市默认 CARD（DEFAULT），现金超市默认 CASH（DEFAULT）；人工纠错置 MANUAL |
| `checkStatus` | enum | 后端判定 | OK / DIFF / PENDING | 超市未绑定优先 PENDING（高于 DIFF）；校验不过 DIFF；PENDING/DIFF 不扣卡 |
| `aliases` | varchar(512) | 否 | null、空、中文逗号、跨卡重复 | 归一为逗号分隔；同 `user_id` 下与任意卡名/别名冲突时拒绝保存 |
| `currentBalance` / `amount`（卡） | decimal(12,2) | 是/否 | null、0、负数、充值 >0、校正目标余额 | 初始/校正 ≥0；充值 >0；余额不足挂起不扣并留痕 |
| `purchaseTime` | datetime | 否 | null→now、`yyyy-MM-dd HH:mm:ss`、`yyyy-MM-dd HH:mm`、`yyyy-MM-dd`、非法格式 | 逐格式解析，失败回退当前时间（DateUtils.now()） |

---

## 2. 状态机分析

### 2.1 小票校验状态
```
[占位] PENDING ──(OSS+AI成功, 超市已绑定, 金额校验通过, 卡余额充足)──> OK ──(扣卡 CONSUME)
   │                                                                 │
   ├──(超市未绑定 | 卡余额不足)──> PENDING（不扣卡，补绑/充值后转 OK 并补扣）
   └──(金额校验超差)──> DIFF（不扣卡，纠错 payAmount/明细后转 OK 并补扣）
OK ──(只改商品归一/备注)──> OK（无卡流水）
OK ──(改 payAmount/payWay/marketCardId/checkStatus)──> REVERSE 冲正 ──> 按新状态重扣/挂起
任意 ──(DELETE)──> REVERSE 冲正 + 逻辑删除(image_hash 偏移 _del_<id>) + 删除 OSS 原图
```

### 2.2 卡流水类型
```
INIT（初始余额，正负 0）→ RECHARGE（+）→ CONSUME（−）→ REVERSE（+，幂等冲正）→ ADJUST（±，仅手工校正）
```
- `REVERSE` 幂等：按 `receipt_id` 求净额，冲正后净额为 0，重复调用返回 0。
- 行锁：`SELECT ... FOR UPDATE` 锁定卡行后同事务更新 `current_balance` 与流水 `balance_after`。

---

## 3. 权限矩阵

| 角色 | 菜单/按钮 | 私有表读（user_id 维） | 私有表写 | 全局标准商品库 |
| --- | --- | --- | --- | --- |
| `super_super` | 全部 5 权限码 | 全量（超管直通） | 允许 | 读写 |
| `family_admin` | 全部 5 权限码 | 本机构成员数据 | 仅本人（实体断言要求 `userId` 匹配） | 读写 |
| `finance_user` | 全部 5 权限码 | 仅本人 | 仅本人 | 读写 |
| 其他角色 | 无菜单/无权限码 | 拒绝（403） | 拒绝（403） | 仅通过有菜单角色访问 |

**DataPermission 红线**：5 张私有表（`receipt_market_card_info_t`、`receipt_market_card_txn_info_t`、`receipt_info_t`、`receipt_item_info_t`、`receipt_product_alias_info_t`）的列表/详情统计必须走挂 `@DataPermission(field = "user_id")` 的自定义 Mapper 方法；禁止 MyBatis-Plus 默认 `page()/updateById()/removeBatchByIds()` 直查直改（实体级按 ID 写前必须调用 `ReceiptDataScopeSupport.assertAccessible`）。`receipt_product_info_t` 不挂用户级数据权限。

---

## 4. 测试用例规划

### 4.1 单元（已落地）
| 用例 | 位置 | 覆盖点 |
| --- | --- | --- |
| `ReceiptAmountSupportTest`（7） | `finance_boot/src/test/.../ReceiptAmountSupportTest.java` | `amount/actualAmount` 计算、单价反推、折扣校验、状态机优先级与容差、支付方式默认、时间解析、类型白名单 |
| `ReceiptAiServiceParseContractTest`（3） | `.../ReceiptAiServiceParseContractTest.java` | OCR JSON 契约、Markdown 围栏剥离、负数/空明细拒绝、视觉请求参数 |
| `ReceiptImageUtilTest`（2） | `.../ReceiptImageUtilTest.java` | SHA-256 稳定性、长边压缩 ≤1600、非图片拒绝 |
| `AiPromptBuilderMultimodalTest`（2） | `ai_boot/src/test/.../AiPromptBuilderMultimodalTest.java` | 纯文本向后兼容、多模态 content part 组装 |
| `AiAnalyzeVisionCacheFingerprintTest`（1） | `ai_boot/src/test/.../AiAnalyzeVisionCacheFingerprintTest.java` | 不同图片不共用缓存指纹 |
| `receiptNormalize.test.mts`（4） | `alex_miaosha_front/tests/unit/` | `*Id` 递归转 String 契约锁 |
| `ReceiptPendingSummaryContractTest`（3） | `finance_boot/src/test/.../ReceiptPendingSummaryContractTest.java` | `pendingSummary` 数据权限注解、`i.user_id = r.user_id` 关联约束、去重计数、VO 零值 |
| `receiptCompareMobile.test.ts`（7） | `alex_miaosha_mobile/tests/unit/` | 移动端 ID 归一化、徽章优先级、金额/称重单价、筛选映射、多超市分组走势与空心价签点几何 |
| `haptics.test.ts`（7） | `alex_miaosha_mobile/tests/unit/` | `triggerHaptic` 各模式 `navigator.vibrate` pattern 与静默降级 |

### 4.2 集成（待联调环境）
- `IT-1` 上传真实纸质小票：明细（名/单价/数量/逐项折扣/折前与折后小计）+ 整单优惠 + 实付正确入库，原图签名直链可查看。
- `IT-2` 同图重复/并发上传：仅入库 1 条、仅扣卡 1 次、无孤立 OSS 文件；`duplicate=true` 返回已有小票。
- `IT-3` 识别/入库失败补偿：OSS 文件删除、PENDING 占坑逻辑删除并偏移 `image_hash`，同图可重试。
- `IT-4` 同商品两家超市各买一次：走势图两点不同颜色、最低价榜正确；待归一明细不进走势。
- `IT-5` 有卡超市自动扣卡、现金超市不扣卡；含整单满减不被误标 DIFF；卡余额 = 初始 + 充值 − 消费 + 冲正 + 校正。
- `IT-6` DIFF / PENDING / 卡余额不足均不扣卡；纠错或绑定后状态转 OK 并自动补扣。
- `IT-7` 价签照片：走势空心点，不进消费统计与卡余额。
- `IT-8` 已扣卡小票改金额 → `REVERSE` + 重扣流水，余额与走势同步；仅改商品归一不产生多余流水；作废后余额退回且同图可重传。
- `IT-9` 跨用户/跨机构访问：普通用户传他人小票/卡 ID 修改或删除返回 403；列表不返回他人数据。
- `IT-10` 别名跨卡冲突拒绝保存；待归一确认沉淀别名，冲突映射拒绝。
- `IT-11` `GET /receipt/pending-summary` 与 `pendingOnly=true` 分页：DIFF/PENDING/待归一并集去重准确，跨用户数据不泄漏（`@DataPermission` 生效）。

### 4.3 E2E / AI（待真机与视觉模型就绪）
- PC 端 Midscene + Playwright 按 `data-testid` 走查 5 个 Tab 与 `detailLoading` 骨架屏防穿透，禁用中文文案精确匹配与 `waitForTimeout`。
- 移动端 Midscene + Playwright 在 `390×844`（`isMobile` + `hasTouch`）下走查：上传原图 → 列表/详情原图 → `detailLoading` 骨架屏 → 待归一确认 → 作废退卡 → 多超市走势空心价签点 → 购物卡横向切换与充值/流水；`installHapticProbe` 断言触感副作用，测试数据 try/finally 经 API 清理。
- 真实小票 + 价签照片跑通第 9 节验收六条，测试数据 try/finally 通过 API 清理。

---

## 5. 不测理由（必填）

| 项 | 不测理由 |
| --- | --- |
| 第三方 SenseNova 视觉模型识别准确率 | 外部模型输出非确定性；仅锁 `ReceiptOcrVo` JSON 契约与后端金额/归一逻辑，准确率由人工验收真实小票样本覆盖 |
| OSS Garage 真实对象存储读写 | 由 OSS 模块自身测试与现网联调覆盖；本模块以 Mockito 锁 `OssApi.add/getFileInfo/delete` 调用与补偿分支 |
| 前端价格走势 SVG 像素级视觉回归 | 纯 SVG 渲染无复杂交互，用 `data-testid="price-trend-svg"` + 断言点数量/颜色/空心标记即可，不做截图快照比对 |
| 移动端物理振动马达振幅与弱网真实上传耗时 | 仅通过 `installHapticProbe` 拦截 `navigator.vibrate` 断言调用次数与 pattern，不测硬件振幅；弱网上传耗时由真机人工验收，E2E 不注入随机网络抖动 |
| 数据库唯一键与行锁在 H2 上的行为 | H2 与 MySQL  InnoDB 行锁/唯一键语义不同，必须在现网 MySQL 集成环境验证，不用 H2 假阳性替代 |

---

## 6. 覆盖率目标

按 `TESTING_STANDARD.md` 后端 70% 单元 / 25% 集成 / 5% AI，PC 端 60% / 25% / 15%，移动端 55% / 25% / 20%。核心必达：`ReceiptAmountSupport`（金额与状态机）100% 分支、`ReceiptMarketCardServiceImp`（扣卡/冲正/余额不足）≥85% 行、`ReceiptAiService`（契约校验）≥90% 行、PC 与移动端 `normalizeReceiptIds` 100% 分支、移动端 `buildTrendGeometry` 价签空心点不跨超市串线 100% 覆盖。
