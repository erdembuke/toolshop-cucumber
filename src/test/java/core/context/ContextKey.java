package core.context;

/**
 * Names of the values that steps share through ScenarioContext.
 * An enum instead of the free text, so a typo is a compile error, not a runtime suprise.
 */
public enum ContextKey {
    PRODUCT_NAME,
    PRODUCT_PRICE,
    CART_TOTAL,
}
