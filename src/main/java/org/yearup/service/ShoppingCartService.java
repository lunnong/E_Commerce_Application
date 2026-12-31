package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        ShoppingCart cart = new ShoppingCart();
        List<CartItem> rows = shoppingCartRepository.findByUserId(userId);

        for (CartItem row : rows)
        {
            Product product = productService.getById(row.getProductId());

            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            item.setQuantity(row.getQuantity());

            cart.add(item);
        }

        return cart;
    }

    // add additional methods here
    public ShoppingCart addProduct(int userId, int productId)
    {
        if (productService.getById(productId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (row == null)
        {
            row = new CartItem();
            row.setUserId(userId);
            row.setProductId(productId);
            row.setQuantity(1);
        }
        else
        {
            row.setQuantity(row.getQuantity() + 1);
        }

        shoppingCartRepository.save(row);
        return getByUserId(userId);
    }

    public ShoppingCart updateProduct(int userId, int productId, int quantity)
    {
        CartItem row = shoppingCartRepository.findByUserIdAndProductId(userId, productId);

        if (row != null) {
            row.setQuantity(quantity);
            shoppingCartRepository.save(row);
        }

        return getByUserId(userId);
    }

    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        shoppingCartRepository.deleteByUserId(userId);
        return getByUserId(userId);
    }
}
