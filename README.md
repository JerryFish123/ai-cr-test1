# aicrtest2 · 商品后台 API

Spring Boot 3 + JPA + H2 内存库，提供商品**增 / 删 / 改**三个接口（演示用）。

## 启动

```bash
cd aicrtest2
mvn spring-boot:run
```

服务默认：`http://localhost:8080`  
H2 控制台：`http://localhost:8080/h2-console`（JDBC URL 用 `jdbc:h2:mem:productdb`）

## API

### 1. 新增商品

`POST /api/products`

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "演示音箱",
    "description": "蓝牙音箱",
    "price": 199.00,
    "stock": 50,
    "status": "ON_SALE"
  }'
```

### 2. 修改商品

`PUT /api/products/{id}`

```bash
curl -s -X PUT http://localhost:8080/api/products/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "演示音箱 Pro",
    "description": "升级版",
    "price": 259.00,
    "stock": 40,
    "status": "ON_SALE"
  }'
```

### 3. 删除商品

`DELETE /api/products/{id}`

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:8080/api/products/1
```

成功返回 `204`。

## 目录

```text
src/main/java/com/aicr/product/
  ProductAdminApplication.java
  controller/ProductController.java
  service/ProductService.java
  repository/ProductRepository.java
  entity/Product.java
  dto/ProductCreateRequest.java
  dto/ProductUpdateRequest.java
```
