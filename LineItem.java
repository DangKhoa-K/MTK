
package com.tdmu.phonestore.domain;

public class LineItem {
    private final Product product;
    private final int quantity;
    public LineItem(Product product, int quantity) { this.product = product; this.quantity = quantity; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double subTotal() { return product.getPrice() * quantity; }
}
