# aicrtest2 · 商品后台 API

Spring Boot 3 + JPA + H2。分支 `aicrtest`：查询 API + 新增二次改造。

## 启动

```bash
mvn spring-boot:run
```

## API 一览

| 能力 | 方法 | 路径 |
|------|------|------|
| 查询列表 | `GET` | `/api/products?keyword=&status=&categoryCode=&page=&size=` |
| 查询详情 | `GET` | `/api/products/{id}` |
| 新增（改造） | `POST` | `/api/products` |
| 修改 | `PUT` | `/api/products/{id}` |
| 删除 | `DELETE` | `/api/products/{id}` |

### 新增（改造后）示例

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{
    "skuCode": "SPK-001",
    "categoryCode": "ELEC",
    "name": "演示音箱",
    "description": "蓝牙音箱",
    "price": 199.00,
    "stock": 50,
    "status": "ON_SALE"
  }'
```

### 查询示例

```bash
curl -s 'http://localhost:8080/api/products?keyword=音箱&page=0&size=20'
curl -s http://localhost:8080/api/products/1
```

## PRD

本地 PRD（Word/Markdown）放在 `doc/`，该目录已加入 `.gitignore`，不随仓库提交。
开 PR 演示时请手动把 `doc/PRD-aicrtest-商品查询与新增二次改造.docx` 挂到 PR Description 附件。
