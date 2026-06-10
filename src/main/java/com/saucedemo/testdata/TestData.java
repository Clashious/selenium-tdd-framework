package com.saucedemo.testdata;

public class TestData {

    // ─── Valid Login Credentials ───────────────────────────────
    public static final String VALID_USERNAME   = "standard_user";
    public static final String VALID_PASSWORD   = "secret_sauce";

    // ─── Invalid Login Credentials ─────────────────────────────
    public static final String INVALID_USERNAME = "wrong_user";
    public static final String INVALID_PASSWORD = "wrong_password";

    // ─── Locked Out User ────────────────────────────────────────
    public static final String LOCKED_USERNAME  = "locked_out_user";

    // ─── Product Names ───────────────────────────────────────────
    public static final String PRODUCT_1        = "Sauce Labs Backpack";
    public static final String PRODUCT_2        = "Sauce Labs Bike Light";

    // ─── Expected Page Titles ────────────────────────────────────
    public static final String LOGIN_PAGE_TITLE     = "Swag Labs";
    public static final String PRODUCTS_PAGE_TITLE  = "Products";
    public static final String CART_PAGE_TITLE      = "Your Cart";
    public static final String CHECKOUT_PAGE_TITLE  = "Checkout: Your Information";

    // ─── Expected Error Messages ─────────────────────────────────
    public static final String INVALID_LOGIN_ERROR =
        "Epic sadface: Username and password do not match any user in this service";

    public static final String LOCKED_USER_ERROR =
        "Epic sadface: Sorry, this user has been locked out.";

    // ─── Cart Badge Values ───────────────────────────────────────
    public static final String CART_BADGE_ONE   = "1";
    public static final String CART_BADGE_TWO   = "2";
}