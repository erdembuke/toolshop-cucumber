package core.context;

/**
 * Names of the values that steps share through ScenarioContext.
 * An enum instead of the free text, so a typo is a compile error, not a runtime suprize.
 */
public enum ContextKey {
    CURRENT_USER,
    LAST_RESPONSE,
    PRODUCT_NAME,
    PRODUCT_PRICE,
    CART_TOTAL
}
