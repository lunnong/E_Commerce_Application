# EasyShop E-Commerce API

## Overview

EasyShop is an online store with a Spring Boot REST API backend and a MySQL database. Shoppers can browse and search products, fill a shopping cart, manage their profile, and check out. Administrators can manage the store's categories and products.

This project started from an existing codebase. The starter code included the database, the front-end website, user registration and login, and a working but buggy product search. The project included fixing reported bugs and building the category, shopping cart, profile, and checkout features.

## Features

### Categories

- View all categories, a single category, or every product in a category
- Add, update, and delete categories (administrators only)

### Products

- Search products by category, price range, and color
- View a single product
- Add, update, and delete products (administrators only)

### Shopping Cart

- View the cart with full product details, line totals, and an overall total
- Add a product, or increase its quantity by 1 if it is already in the cart
- Change the quantity of a product in the cart
- Clear the cart
- Each user has their own cart, which is saved in the database and is still there the next time they log in

### User Profile

- View and update your own name, contact details, and address
- A blank profile is created automatically when a user registers

### Checkout

- Turn the shopping cart into an order, with one line item per product
- Ship to the address in the user's profile
- Save the price of each product at the time of the order
- Clear the cart after the order is placed
- An empty cart cannot be checked out

## Bug Fixes

| Bug | Cause | Fix |
| --- | --- | --- |
| Product search left out products | The search always filtered by featured products | Removed the extra filter |
| Changes to a product's stock were not saved | The update method did not update stock value | Added a missing field |

Both fixes are covered by unit tests, so the bugs cannot come back unnoticed.

There were also several cosmetic bugs in the storefront website, including a mislabeled price slider, a missing product photo, broken images in the cart, and search filters that stayed on after returning to the home page. These were fixed in the front end.

## API Endpoints

| Method | URL | Description | Access |
| --- | --- | --- | --- |
| POST | `/register` | Create an account | Everyone |
| POST | `/login` | Log in and receive a token | Everyone |
| GET | `/categories` | Get all categories | Everyone |
| GET | `/categories/{id}` | Get one category | Everyone |
| GET | `/categories/{id}/products` | Get the products in a category | Everyone |
| POST | `/categories` | Add a category | Admin |
| PUT | `/categories/{id}` | Update a category | Admin |
| DELETE | `/categories/{id}` | Delete a category | Admin |
| GET | `/products` | Search products | Everyone |
| GET | `/products/{id}` | Get one product | Everyone |
| POST | `/products` | Add a product | Admin |
| PUT | `/products/{id}` | Update a product | Admin |
| DELETE | `/products/{id}` | Delete a product | Admin |
| GET | `/cart` | View the cart | Logged in |
| POST | `/cart/products/{productId}` | Add a product to the cart | Logged in |
| PUT | `/cart/products/{productId}` | Change a product's quantity | Logged in |
| DELETE | `/cart` | Clear the cart | Logged in |
| GET | `/profile` | View your profile | Logged in |
| PUT | `/profile` | Update your profile | Logged in |
| POST | `/orders` | Check out | Logged in |

Product search accepts any combination of `cat`, `minPrice`, `maxPrice`, and `subCategory`. For example: `/products?cat=1&minPrice=25&maxPrice=100`

## Technologies Used

- Java
- Spring Boot (Spring Web MVC)
- Spring Data JPA and Hibernate
- Spring Security with JSON Web Tokens (JWT)
- MySQL
- JUnit 5 and Mockito
- Insomnia and Swagger UI
- Maven

## Interesting Code: Checkout

The `checkout` method in `OrderService` turns a user's cart into an order:

```java
@Transactional
public Order checkout(int userId)
{
    ShoppingCart cart = shoppingCartService.getByUserId(userId);

    if (cart.getItems().isEmpty())
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

    Profile profile = profileService.getByUserId(userId);

    Order order = new Order();
    order.setUserId(userId);
    order.setDate(LocalDateTime.now());
    order.setShippingAmount(BigDecimal.ZERO);
    order.setAddress(profile.getAddress());
    order.setCity(profile.getCity());
    order.setState(profile.getState());
    order.setZip(profile.getZip());

    Order savedOrder = orderRepository.save(order);

    for (ShoppingCartItem item : cart.getItems().values())
    {
        OrderLineItem lineItem = new OrderLineItem();
        lineItem.setOrderId(savedOrder.getOrderId());
        lineItem.setProductId(item.getProductId());
        lineItem.setSalesPrice(item.getProduct().getPrice());
        lineItem.setQuantity(item.getQuantity());
        lineItem.setDiscount(item.getDiscountPercent());

        orderLineItemRepository.save(lineItem);
    }

    shoppingCartService.clearCart(userId);

    return savedOrder;
}
```

## How to Run

### Prerequisites

- Java JDK 17 or newer
- MySQL Server and MySQL Workbench
- An IDE such as IntelliJ IDEA

### Running the API

1. Clone or download the project.
2. In MySQL Workbench, run `database/create_database_easyshop.sql` to create the database.
3. Open the project in IntelliJ IDEA and let Maven load.
4. If your MySQL root password is not `password`, set a `DB_PASSWORD` environment variable in the run configuration.
5. Run the `ECommerceApplication` class.
6. Open `http://localhost:8080/swagger-ui/index.html` to explore the API.

The database script creates three demo users: `user`, `admin`, and `george`. The password for each one is `password`.

### Running the Tests

Run `ProductServiceTest` in IntelliJ IDEA. These tests use a mock repository, so they do not need the database.

### Running the Website

The storefront is a separate project: https://github.com/lunnong/capstone-client-easyshop

1. Start the API first.
2. Open the website project in IntelliJ IDEA.
3. Open `index.html` in a browser from the IDE.

## Future Improvements

- [ ] Checkout button on the website, so shoppers can place an order without Insomnia
- [ ] Order history page
- [ ] Reduce a product's stock when it is ordered
- [ ] Sales and discount codes
- [ ] Product options, so products can come in several colors
- [ ] Unit tests for the cart and checkout

## Author: Lunn Ong

Created as a Java capstone project to demonstrate:

- REST API design with Spring Boot
- Layered architecture (controllers, services, and repositories)
- Database access with Spring Data JPA
- Authentication and role-based access
- Finding and fixing bugs in an existing codebase
- Unit testing with JUnit and Mockito
- API testing with Insomnia
