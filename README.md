# EasyShop REST API

EasyShop is a sample online store backed by a REST API built with Java and Spring Boot. The API runs locally at `http://localhost:8080`.

I built this API as my solo capstone project for Java Academy. The project started with capstone starter code. My work focused on completing, fixing, and testing the required product and category features.

## What it does

**Shoppers can**

* Browse product categories and products
* Filter products by category, minimum price, maximum price and subcategory
* Create an account and log in
* View a product or category by ID

**Admins can also**

* Add, edit and delete products
* Add, edit and delete categories

The API includes starter code for shopping carts and profiles, but those features are not implemented as active endpoints.

## Screenshots

**Setup requests: 7/7 checks passing**

[![Insomnia runner showing all 7 setup checks passing](docs/images/insomnia-tests-0.png)](docs/images/insomnia-tests-0.png)

**Phase 1 category requests: 36/36 checks passing**

[![Insomnia runner showing all 36 category checks passing](docs/images/insomnia-tests-1.png)](docs/images/insomnia-tests-1.png)

**Phase 2 product bug fixes: 26/26 checks passing**

[![Insomnia runner showing all 26 product bug-fix checks passing](docs/images/insomnia-tests-2.png)](docs/images/insomnia-tests-2.png)

## Interesting piece of code: updating a product

`ProductService.update` loads the existing product, copies the editable values from the request and saves that same entity:

```java
    /**
     * Updates an existing product's information.
     * Copies all editable fields (name, price, categoryId, description, subCategory, stock, featured, imageUrl)
     * onto the existing entity before saving.
     *
     * @param productId the ID of the product to update
     * @param product   the updated product fields
     * @return the persisted Product entity
     * @throws java.util.NoSuchElementException if no product exists with the given ID
     */
    public Product update(int productId, Product product)
    {
        // Fetch existing entity first so its identity is preserved
        Product existing = productRepository.findById(productId).orElseThrow();

        // Update all editable product fields including stock
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setStock(product.getStock());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());

        return productRepository.save(existing);
    }
```

Why it is designed this way:

* **It updates the existing row.** The entity loaded by ID keeps its database identity instead of inserting a new product.
* **Every editable field is copied.** Including `stock` prevents the stock-persistence bug from returning.
* **The saved entity is returned.** Callers receive the persisted values, including the product's ID.

## Bugs I fixed

| Bug | Cause | Fix |
| --- | --- | --- |
| `GET /products` left out products that should match | The original search filtered too narrowly and omitted valid products, including non-featured products. | Load all products when no category is selected, or load that category's products, then apply the optional price and subcategory filters. |
| `PUT /products/{id}` did not persist stock changes | The update path did not copy the request's stock value onto the existing product. | Copy and save `stock` with the other editable fields. |

Unit tests cover both fixes, including non-featured products in an unfiltered search and stock in product updates.

## Endpoints

`GET /products` accepts the optional query parameters `cat`, `minPrice`, `maxPrice` and `subCategory`.

| Method | URL | What it does | Who can use it |
| --- | --- | --- | --- |
| `POST` | `/register` | Create a user account and its profile | Anyone |
| `POST` | `/login` | Log in and receive a JWT | Anyone |
| `GET` | `/products` | List products, optionally filtered by category, price range or subcategory | Anyone |
| `GET` | `/products/{id}` | View one product | Anyone |
| `POST` | `/products` | Create a product | Admin |
| `PUT` | `/products/{id}` | Update a product | Admin |
| `DELETE` | `/products/{id}` | Delete a product | Admin |
| `GET` | `/categories` | List categories | Anyone |
| `GET` | `/categories/{id}` | View one category | Anyone |
| `GET` | `/categories/{categoryId}/products` | List the products in a category | Anyone |
| `POST` | `/categories` | Create a category | Admin |
| `PUT` | `/categories/{id}` | Update a category | Admin |
| `DELETE` | `/categories/{id}` | Delete a category | Admin |

There are no active cart, profile or order routes in the controllers.

### Interactive API docs

The API specification is in [`openapi.yaml`](openapi.yaml) and is also served from the application resources. With the API running, open Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

## Built with

* Java 17
* Spring Boot 4.0.2 (Spring MVC, Spring Security, validation and Spring Data JPA)
* JWT authentication with JJWT 0.11.1
* MySQL and MySQL Connector/J
* JUnit 5, Mockito and H2 for tests
* Insomnia for API testing
* Springdoc OpenAPI / Swagger UI 2.6.0
* Maven

## How it's organized

| Layer | Job |
| --- | --- |
| Controllers | Map HTTP requests, enforce roles and return responses |
| Services | Implement product and category logic |
| Repositories | Read and write database records through Spring Data JPA |
| Models | Represent products, categories, users and related data |

### Project structure

The EasyShop SQL script creates `users`, `profiles`, `categories`, `products`, `orders`, `order_line_items` and `shopping_cart`. The other SQL scripts are seed databases for other capstone store examples.

```
e-commerce-api/
├── .github/
│   ├── capstone-issues/
│   │   ├── 01-bug-search.md
│   │   └── 02-bug-update.md
│   └── workflows/
│       └── bootstrap-capstone-project.yml
├── .mvn/
│   └── wrapper/
│       ├── maven-wrapper.jar
│       └── maven-wrapper.properties
├── database/
│   ├── create_database_btspickleballpopup.sql
│   ├── create_database_clothingstore.sql
│   ├── create_database_easyshop.sql
│   ├── create_database_grocerystore.sql
│   ├── create_database_recordshop.sql
│   └── create_database_videogamestore.sql
├── docs/
│   └── images/
│       ├── insomnia-tests-0.png
│       ├── insomnia-tests-1.png
│       └── insomnia-tests-2.png
├── src/
│   ├── main/
│   │   ├── java/org/yearup/
│   │   │   ├── controllers/
│   │   │   │   ├── AuthenticationController.java
│   │   │   │   ├── CategoriesController.java
│   │   │   │   ├── ProductsController.java
│   │   │   │   └── ShoppingCartController.java
│   │   │   ├── models/
│   │   │   │   ├── authentication/
│   │   │   │   │   ├── Authority.java
│   │   │   │   │   ├── LoginDto.java
│   │   │   │   │   ├── LoginResponseDto.java
│   │   │   │   │   └── RegisterUserDto.java
│   │   │   │   ├── CartItem.java
│   │   │   │   ├── Category.java
│   │   │   │   ├── Product.java
│   │   │   │   ├── Profile.java
│   │   │   │   ├── ShoppingCart.java
│   │   │   │   ├── ShoppingCartItem.java
│   │   │   │   └── User.java
│   │   │   ├── repository/
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   ├── ProductRepository.java
│   │   │   │   ├── ProfileRepository.java
│   │   │   │   ├── ShoppingCartRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/
│   │   │   │   ├── jwt/
│   │   │   │   │   ├── JWTFilter.java
│   │   │   │   │   └── TokenProvider.java
│   │   │   │   ├── JwtAccessDeniedHandler.java
│   │   │   │   ├── JwtAuthenticationEntryPoint.java
│   │   │   │   ├── SecurityUtils.java
│   │   │   │   ├── UserModelDetailsService.java
│   │   │   │   ├── UserNotActivatedException.java
│   │   │   │   └── WebSecurityConfig.java
│   │   │   ├── service/
│   │   │   │   ├── CategoryService.java
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── ProfileService.java
│   │   │   │   ├── ShoppingCartService.java
│   │   │   │   └── UserService.java
│   │   │   └── ECommerceApplication.java
│   │   └── resources/
│   │       ├── static/openapi.yaml
│   │       ├── banner-clothingstore.txt
│   │       ├── banner-easyshop.txt
│   │       ├── banner-grocerystore.txt
│   │       ├── banner-recordshop.txt
│   │       ├── banner-videogamestore.txt
│   │       └── banner.txt
│   └── test/
│       ├── java/org/yearup/
│       │   ├── controllers/
│       │   │   ├── CategoriesControllerTest.java
│       │   │   └── ProductsControllerTest.java
│       │   ├── repository/
│       │   │   └── ProductRepositoryTest.java
│       │   └── service/
│       │       ├── CategoryServiceTest.java
│       │       └── ProductServiceTest.java
│       └── resources/
│           ├── application.properties
│           ├── test-data.sql
│           └── test-insert-data.sql
├── .gitignore
├── insomnia.json
├── mvnw
├── mvnw.cmd
├── openapi.yaml
├── pom.xml
└── README.md
```

The `application.properties` is the test resource shown above.

### Class diagrams

Green marks the added test classes, yellow marks the product and category classes changed for the capstone work, and gray marks starter application classes.

**Request and test flow**

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    class ProductsController:::updated
    class CategoriesController:::updated

    class ProductService:::updated
    class CategoryService:::updated

    class ProductRepository:::starter
    class CategoryRepository:::starter

    class ProductsControllerTest:::added
    class CategoriesControllerTest:::added
    class ProductServiceTest:::added
    class CategoryServiceTest:::added
    class ProductRepositoryTest:::added

    ProductsController --> ProductService
    CategoriesController --> CategoryService
    CategoriesController --> ProductService
    ProductService --> ProductRepository
    CategoryService --> CategoryRepository

    ProductsControllerTest ..> ProductsController
    CategoriesControllerTest ..> CategoriesController
    ProductServiceTest ..> ProductService
    CategoryServiceTest ..> CategoryService
    ProductRepositoryTest ..> ProductRepository

    classDef added fill:#d9f2e0,stroke:#1f7a3f,color:#000
    classDef updated fill:#fff1cc,stroke:#a86b00,color:#000
    classDef starter fill:#ececec,stroke:#777,color:#000
```

`ShoppingCartController` and `ShoppingCartService` are starter scaffolding only: the controller has no REST annotations and the service methods return no implemented behavior.

**Core data models**

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    class Product:::starter
    class Category:::starter
    class User:::starter
    class Profile:::starter
    class CartItem:::starter
    class ShoppingCart:::starter
    class ShoppingCartItem:::starter

    Product --> Category : categoryId
    User --> Profile : userId
    User --> CartItem : userId
    CartItem --> Product : productId
    ShoppingCart --> ShoppingCartItem : contains
    ShoppingCartItem --> Product : product

    classDef added fill:#d9f2e0,stroke:#1f7a3f,color:#000
    classDef updated fill:#fff1cc,stroke:#a86b00,color:#000
    classDef starter fill:#ececec,stroke:#777,color:#000
```

## Run it yourself & tests

1. Install Java 17 and MySQL, then clone this repository.
2. Create and seed the EasyShop database:

   ```bash
   mysql -u YOUR_MYSQL_USERNAME -p < database/create_database_easyshop.sql
   ```

3. Create `src/main/resources/application.properties` with your local MySQL credentials:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/easyshop
   spring.datasource.username=YOUR_MYSQL_USERNAME
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.jpa.hibernate.ddl-auto=none
   spring.jpa.show-sql=true
   ```

4. Start the API:

   ```bash
   ./mvnw spring-boot:run
   ```

   If your checkout does not mark `mvnw` as executable, run `chmod +x mvnw` once before this command.

5. Use the demo accounts in `insomnia.json`: `admin` / `admin123` and `user` / `user123`. The SQL seed also creates `george`; its plaintext password is not documented in the collection.

Run the automated tests with:

```bash
./mvnw test
```

There are **27 JUnit tests** in the repository, and `./mvnw test` passes. The saved Insomnia screenshots show **7/7 setup checks, 36/36 category checks and 26/26 Phase 2 checks passing** (69 checks total across those runs).

## Future versions

1. Finish the shopping cart controller and service, then add authenticated cart endpoints and tests.
2. Implement profile management and order checkout/history instead of leaving those areas as starter code.
3. Add checkout safeguards such as inventory validation and payment processing.

## Author

jaysquaredaguana | [GitHub](https://github.com/jaysquaredaguana)
