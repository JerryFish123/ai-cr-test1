# PRD：商品查询与新增二次改造

| 项 | 内容 |
|----|------|
| 文档版本 | v1.0 |
| 迭代代号 | aicrtest |
| 产品 | 商品后台 API（ai-cr-test1） |
| 编写日期 | 2026-08-17 |
| 文档状态 | 已定稿（本期开发依据） |

---

## 1. 背景与目标

### 1.1 背景

当前商品后台已具备「新增 / 修改 / 删除」能力，但运营与二次开发场景下缺少统一查询入口；同时既有「新增」接口缺少业务主键（SKU）与类目约束，容易产生重复商品与脏数据。

### 1.2 本期目标

完成本期 **两个改动大项**：

1. **新增商品查询 API**（按 ID 查询 + 条件分页列表）
2. **商品新增 API 二次改造**（强制 SKU / 类目，SKU 唯一冲突处理）

### 1.3 非目标（本期不做）

- 修改 / 删除接口的字段结构升级（SKU 变更、批量删除等）
- 权限鉴权与多租户隔离
- 复杂搜索（全文检索、价格区间排序多维组合以外的能力）
- 对接真实 MySQL 生产库（本期可继续使用 H2 / 兼容 JPA）

---

## 2. 范围总览

| 章节 | 改动大项 | 优先级 |
|------|----------|--------|
| 3 | 商品查询 API | P0 |
| 4 | 商品新增 API 二次改造 | P0 |

---

## 3. 改动大项一：商品查询 API

### 3.1 需求说明

提供只读查询能力，支撑后台列表页与详情页：

- 按商品 ID 查询单条详情
- 按关键字 / 状态 / 类目分页查询列表

### 3.2 功能清单

| 编号 | 功能 | 说明 |
|------|------|------|
| 3.2.1 | 按 ID 查询 | `GET /api/products/{id}`；不存在返回 404 |
| 3.2.2 | 分页列表查询 | `GET /api/products`；支持 `keyword` / `status` / `categoryCode` / `page` / `size` |
| 3.2.3 | 关键字匹配 | `keyword` 对商品名称、SKU 编码模糊匹配（大小写不敏感） |
| 3.2.4 | 状态筛选 | `status` 精确匹配：`ON_SALE` / `OFF_SALE` / `DRAFT` |
| 3.2.5 | 类目筛选 | `categoryCode` 精确匹配 |
| 3.2.6 | 分页约定 | `page` 从 0 开始；`size` 默认 20，最大 100；按 `updatedAt` 倒序 |

### 3.3 接口契约

#### 3.3.1 按 ID 查询

- **Method / Path**：`GET /api/products/{id}`
- **成功**：`200` + 商品完整字段
- **失败**：`404`，`message` 含「商品不存在」

#### 3.3.2 分页列表

- **Method / Path**：`GET /api/products`
- **Query**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| keyword | string | 否 | 名称或 SKU 模糊搜索 |
| status | string | 否 | 状态精确筛选 |
| categoryCode | string | 否 | 类目精确筛选 |
| page | int | 否 | 默认 0 |
| size | int | 否 | 默认 20，上限 100 |

- **响应体**：

| 字段 | 类型 | 说明 |
|------|------|------|
| items | array | 商品列表 |
| total | long | 符合条件的总条数 |
| page | int | 当前页 |
| size | int | 每页大小 |

### 3.4 验收标准

1. 存在商品 ID=1 时，`GET /api/products/1` 返回该商品且含 `skuCode`、`categoryCode`。
2. 不存在的 ID 返回 HTTP 404。
3. 创建至少 2 条不同类目商品后，按 `categoryCode` 筛选仅返回对应类目。
4. `keyword` 可命中名称或 SKU；空条件返回分页全部（受 size 限制）。
5. `size=200` 时服务端按上限 100 截断或等价安全处理。

---

## 4. 改动大项二：商品新增 API 二次改造

### 4.1 需求说明

在既有 `POST /api/products` 基础上做二次开发：新增业务必填字段与唯一性约束，避免无 SKU 的「裸新增」。

### 4.2 功能清单

| 编号 | 功能 | 说明 |
|------|------|------|
| 4.2.1 | 必填 SKU | 请求体必须包含 `skuCode`；格式：字母数字下划线中划线 |
| 4.2.2 | 必填类目 | 请求体必须包含 `categoryCode` |
| 4.2.3 | SKU 唯一 | 库内已存在相同 `skuCode` 时返回 `409 Conflict` |
| 4.2.4 | 状态枚举 | `status` 仅允许 `ON_SALE` / `OFF_SALE` / `DRAFT`；缺省为 `ON_SALE` |
| 4.2.5 | 原有字段保留 | `name` / `description` / `price` / `stock` 校验规则保持或等价增强 |
| 4.2.6 | 响应回写 | 创建成功返回完整商品对象（含 id、skuCode、categoryCode、时间戳） |

### 4.3 请求字段（相对一期变更）

| 字段 | 一期 | 本期 | 说明 |
|------|------|------|------|
| skuCode | 无 | **必填** | 业务唯一键 |
| categoryCode | 无 | **必填** | 类目编码 |
| name | 必填 | 必填 | 不变 |
| description | 可选 | 可选 | 不变 |
| price | 必填 | 必填 | > 0 |
| stock | 必填 | 必填 | ≥ 0 |
| status | 可选字符串 | 可选枚举 | 受限枚举 |

### 4.4 接口契约

- **Method / Path**：`POST /api/products`
- **成功**：`201 Created` + 商品实体
- **参数错误**：`400`（校验失败明细）
- **SKU 冲突**：`409`，`message` 含「SKU 已存在」

#### 请求示例

```json
{
  "skuCode": "SPK-001",
  "categoryCode": "ELEC",
  "name": "演示音箱",
  "description": "蓝牙音箱",
  "price": 199.00,
  "stock": 50,
  "status": "ON_SALE"
}
```

### 4.5 验收标准

1. 缺少 `skuCode` 或 `categoryCode` 时返回 400，不落库。
2. 合法请求首次创建返回 201，响应含生成的 `id` 与写入的 `skuCode`。
3. 使用相同 `skuCode` 再次创建返回 409。
4. `status` 传入非法值（如 `ONLINE`）返回 400。
5. 不传 `status` 时默认 `ON_SALE`。

---

## 5. 数据模型变更

`product` 表新增字段：

| 字段 | 类型 | 约束 |
|------|------|------|
| sku_code | varchar(64) | NOT NULL，UNIQUE |
| category_code | varchar(32) | NOT NULL |

原有 `name` / `description` / `price` / `stock` / `status` / 时间戳字段保留。

---

## 6. 风险与兼容性

| 风险 | 说明 | 处理 |
|------|------|------|
| 旧客户端仍按一期无 SKU 调用新增 | 会 400 | 同步更新调用方 / 文档 |
| 历史无 SKU 数据 | H2 内存库重启可清空；若持久化需迁移脚本 | 本期演示环境可接受重建 |
| 查询与新增并发 | SKU 唯一依赖 DB 约束 + 应用层预检 | 以 DB 唯一约束为最终保障 |

---

## 7. 里程碑

| 里程碑 | 内容 |
|--------|------|
| M1 | 查询 API（列表 + 详情）可联调 |
| M2 | 新增二次改造（SKU/类目/409）可联调 |
| M3 | 本 PRD 验收用例全部通过 |

---

## 8. 附录：联调 curl

```bash
# 新增（改造后）
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"skuCode":"SPK-001","categoryCode":"ELEC","name":"演示音箱","price":199,"stock":50}'

# 列表查询
curl -s 'http://localhost:8080/api/products?keyword=音箱&page=0&size=20'

# 详情查询
curl -s http://localhost:8080/api/products/1
```
