# Toolshop Test Cases: UI & API

Last updated: 2026-12-06. This file is the single source of truth for the test backlog; update it in the same pull request as the code it describes.

## Scope and conventions

This is the practice backlog for the Toolshop project: 88 UI cases, 56 API cases and 8 hybrid cases, more than we will automate. Each case maps to one Gherkin scenario (or one Scenario Outline).

- **Target:** UI at https://practicesoftwaretesting.com, API at https://api.practicesoftwaretesting.com (Swagger: `/api/documentation`).
- **ID format:** `UI-<AREA>-NN` and `API-<AREA>-NN`, e.g. `UI-AUTH-03`. The ID goes into the scenario as a tag (`@UI-AUTH-03`) so a failing Allure result points back to this file.
- **Priority:** P1 = smoke, must pass on every PR; P2 = regression; P3 = nice-to-have, edge cases.
- **DD:** Y = Scenario Outline candidate with an Examples table.

**Decision (2026-11-29):** tests run against the hosted main version (Sprint 5) above. No Docker, no local install. The site also has a `with-bugs` copy with deliberately planted bugs; running the finished suite against it is an optional later exercise ([README](https://github.com/testsmith-io/practice-software-testing)).

### Evidence: how sure is each expected result

Every case has an **Evidence** column. Only `API`, `SRC` and `RUN` results may be copied into assertions as they stand. Quoted texts are exact copies from those sources (casing and final period included).

| Code | Meaning | Safe to assert as written? |
| --- | --- | --- |
| `API` | Observed in a live API call | Yes |
| `SRC` | Read from the site's own source: `assets/i18n/en.json` or the Angular JS bundle | Yes for texts; UI behaviour around it still to confirm in the browser |
| `RUN` | Observed in a live Selenium run of this framework | Yes |
| `SPEC` | Only in the OpenAPI spec, not called live | No, call it once first |
| `UNVERIFIED` | Assumption from general knowledge of the site | No, check on the live site before writing the step |

If an `UNVERIFIED` result turns out wrong at build time, fix it here first, then in the code.

### Tag strategy

| Tag | Meaning | Run when |
| --- | --- | --- |
| `@smoke` | P1 cases, fast critical path | Every PR |
| `@regression` | All P1 + P2 cases | Nightly, before merge to main |
| `@ui` / `@api` / `@hybrid` | Layer | Select a layer in CI jobs |
| `@auth`, `@catalog`, `@cart`, `@checkout`, `@account`, `@contact`, `@i18n`, `@users` | Feature area | Local focus runs |
| `@negative` | Invalid input, error paths | Part of regression |
| `@known-issue` | Asserts current, odd behaviour (e.g. API accepts invalid email) | Regression; review if the site changes |
| `@shared-account` | Depends on a shared demo account (e.g. admin) that anyone on the internet can lock | Exclude from the PR gate: `@smoke and not @shared-account` |
| `@wip` | Not ready, excluded by default (`cucumber.filter.tags=not @wip`) | Never in CI |
| `@serial` | Must not run in parallel (shared account state) | Separate non-parallel job |

### Test accounts and data rules

| Account | Password | Use | Evidence |
| --- | --- | --- | --- |
| Fresh user per scenario | generated (`UserData`) | **Every scenario that needs a logged-in customer**, including plain successful login | - |
| `customer@practicesoftwaretesting.com` | `welcome01` | Do not use in automated tests. Locked since at least 2026-12-03 (login returns 423) | `API` |
| `customer2@practicesoftwaretesting.com` | `welcome01` | Manual exploration only | `API` (login 200 on 2026-12-03) |
| `customer3@practicesoftwaretesting.com` | `pass123` | Manual exploration only; listed in the site README | `UNVERIFIED` |
| `admin@practicesoftwaretesting.com` | `welcome01` | Admin role checks (no way to create a fresh admin); read from secrets (`admin.email`, `admin.password`). Shared, so anyone can lock it | `API` + `RUN` (2026-12-07) |

- **Why fresh users:** the demo accounts are shared with everyone on the internet. On 2026-12-03 `customer@` was locked by someone else, which broke a valid-login test that had done nothing wrong.
- **How fresh users are created:** through the API (`UserSetup.registerNewCustomer()`), in well under a second. Registering through the UI form takes 3.6 to 7.5 seconds per scenario and makes every logged-in test depend on the registration form, so the UI form is used only by the registration cases (UI-AUTH-10 to 16).
- **Account lockout (`API`):** 3 wrong passwords in a row lock the account; the 4th attempt returns 423, even with the correct password. How long the lock lasts is unknown. Wrong-password tests always use a fresh user.
- Parallel isolation: every fresh user gets a unique email (`<prefix>-<uuid>@example.com`), so parallel scenarios never share an account.
- Product names, prices and stock are seeded data and may change on a site reset, so assertions use values read at runtime and kept in scenario state objects (for example a future `CartState`) where possible.
- Credentials and base URLs live in config/secrets, never in feature files; features reference roles like "a registered customer".

### Environment notes

Things the framework already handles, recorded here so nobody removes them by accident:

- **Browser language is fixed to `en-US`** (`browser.language` in config). The site renders texts in the browser's language: on a Turkish machine the account page title is "Hesabım" instead of "My account". Chrome needs the `intl.accept_languages` preference; the `--lang` argument alone does not work on macOS (`RUN`).
- **Every API request sends `Accept: application/json`.** Without it, validation errors come back as a 302 redirect to an HTML page instead of a 422 JSON body (`API`).
- **REST Assured 6.x, not 5.x.** REST Assured 5.3 to 5.5 throws an exception on a 401 response to a GET request from this API, so "no token gives 401" checks cannot be written with it. 6.3.0 returns the 401 normally (`RUN`).

## Complexity tiers

UI: 28 simple, 42 medium, 18 complex. API: 31 simple, 18 medium, 7 complex. We write the simple tier first.

| Tier | UI rule | API rule |
| --- | --- | --- |
| Simple | One or two pages, no data written, no login (or the admin account); assertion on a visible text, a field or a short list | One request (or a GET plus a lookup), no token, or a single POST with a unique email |
| Medium | Needs a fresh user, a Scenario Outline with many rows, list order/filter checks, values carried between pages, or a file upload | Needs a token, a cart created first, or a short chain of 2 to 3 calls |
| Complex | Full checkout or payment step, guest/login switch mid-flow, slider dragging, lockout, UI + API in one test | Token lifecycle (refresh, logout), two users, lockout, or a full order chain |

### UI cases by tier

| Area | Simple | Medium | Complex |
| --- | --- | --- | --- |
| Auth | AUTH-02, 04, 05, 06, 08, 09, 16, 20, 23 | AUTH-01, 03, 07, 10, 11, 12, 13, 14, 15, 17, 18, 19, 22 | AUTH-21 |
| Catalog | CAT-01, 02, 03, 06, 15 | CAT-04, 05, 07, 08, 10, 11, 12, 13, 16 | CAT-09, 14 |
| Product | PRD-02, 03, 04, 05, 06 | PRD-01, 07, 08 | - |
| Cart | CART-01 | CART-02, 03, 04, 05, 06, 07, 08 | CART-09 |
| Checkout | - | CHK-04 | CHK-01, 02, 03, 05, 06, 07, 08, 09, 10, 11, 12, 13 |
| Account | ACC-07 | ACC-01, 02, 03, 04, 05, 06 | ACC-08 |
| Contact | CON-01, 03, 04 | CON-02, 05, 06 | CON-07 |
| Nav / i18n | NAV-01, 02, I18N-01, 02 | - | - |

UI-AUTH-04 (unknown email) is the safe first negative login case: no real account exists, so nothing can get locked. UI-AUTH-01, 17 and 18 moved to medium on 2026-12-06 because they now use a fresh user instead of a shared account.

### API cases by tier

| Area | Simple | Medium | Complex |
| --- | --- | --- | --- |
| Products, categories, brands | PRD-01 to 13, CAT-01, 02, 03, BRD-01, 02 | - | - |
| Users and auth | USR-01, 03, 04, 05, 06, 07 | USR-02, 08, 10, 13, 16 | USR-09, 11, 12, 14, 15, 17 |
| Carts | CRT-01 | CRT-02 to 09 | - |
| Favorites | FAV-03 | FAV-01, 02, 04 | - |
| Payment, invoices, messages | PAY-01, 02, 03, MSG-01, 02 | INV-02, 03 | INV-01 |

Hybrid: HYB-01 is medium; the other 7 are complex.

## UI: Authentication

23 cases covering login, registration, logout and password flows. Every case that logs in uses a fresh user created through the API.

### Login

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-AUTH-01 | Fresh customer (created through the API) logs in | Account page opens; `data-test=page-title` shows "My account" | P1 | N | `RUN`; automated in `features/ui/login.feature` |
| UI-AUTH-02 | Admin logs in with valid credentials | Redirected to `/admin/dashboard`; `page-title` shows "Sales over the years" | P2 | N | `RUN`; automated in `features/ui/login.feature`. Uses the shared admin account from secrets: anyone can lock it |
| UI-AUTH-03 | Login with wrong password (fresh user) | "Invalid email or password" | P1 | N | `SRC` + `RUN`; automated in `features/ui/login.feature`|
| UI-AUTH-04 | Login with unregistered email | "Invalid email or password" in `data-test=login-error` (API returns the same 401 for unknown email and wrong password, UI maps it to one text) | P2 | N | `RUN` + `API`; automated in `features/ui/login.feature` |
| UI-AUTH-05 | Empty email and/or password | "Email is required" in `email-error` / "Password is required" in `password-error` | P2 | Y | `SRC` + `RUN`; automated in `features/ui/login.feature` |
| UI-AUTH-06 | Malformed email (`abc`, `abc@`, `@x.com`) | "Email format is invalid" in `email-error`. Note: `abc@x` passes the client-side check and gets the server's generic login error | P2 | Y | `RUN` (`abc`, `abc@`, `@x.com`); automated in `features/ui/login.feature` |
| UI-AUTH-23 | Password shorter than 3 characters (`a`) | "Password length is invalid" in `password-error` | P3 | Y | `SRC` (`minLength(3)`) + `RUN`; automated in `features/ui/login.feature` |
| UI-AUTH-07 | Login with the correct password after 3 wrong passwords (fresh user; the 3 failures are sent through the API) | "Account locked, too many failed attempts. Please contact the administrator." Correct password is also rejected | P2 | N | `API` + `RUN`; automated in `features/ui/login.feature`. The failures go through the API because the UI keeps the old error on screen, so repeated UI attempts cannot be synchronised |
| UI-AUTH-08 | Password field masks input, toggle reveals it | Input type switches between password and text | P3 | N | Toggle button exists on the login form (checked manually 2026-12-07); locator and behaviour in code `UNVERIFIED` |
| UI-AUTH-09 | Open `/account` while logged out | Redirected to `/auth/login` (asynchronously, after the app loads); same for `/account/profile` and `/account/favorites`  | P2 | N | `RUN`; automated in `features/ui/protected_pages.feature` |

Login page locators (`RUN`): `email`, `password`, `login-submit`, `login-error` (server error), `email-error` and `password-error` (field validation); account page title: `page-title`. Field validation runs in the browser: messages appear after the first submit, then update while typing, and no request is sent (`RUN`).

### Registration

The form has a house number field and a postcode lookup that fills street, city and state from country + postal code + house number (`SRC`). The country list shows names ("Netherlands (the)") with ISO codes as values (`NL`), and the postal code is validated per country (`SRC`, `RUN`).

Register form locators (`RUN`): `first-name`, `last-name`, `dob` (text, `YYYY-MM-DD`), `country` (select), `postal_code`, `house_number`, `street`, `city`, `state`, `phone`, `email`, `password`, `register-submit`; error messages use `<field>-error`, e.g. `email-error`.

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-AUTH-10 | Register with all valid fields | Account is created and the new user can log in | P1 | N | `RUN` |
| UI-AUTH-11 | Register with an email that already exists | UI text is either "Email is already in use." (i18n) or the API text "A customer with this email address already exists."; confirm which one shows | P2 | N | both texts `SRC`/`API`, which one shows `UNVERIFIED` |
| UI-AUTH-12 | Each required field left empty | "First name is required", "Last name is required", "Date of Birth is required", "Street is required", "Postcode is required", "House number is required", "City is required", "State is required", "Country is required", "Phone is required.", "Email is required", "Password is required" | P2 | Y | `SRC` texts; which fields are required on this form `UNVERIFIED` |
| UI-AUTH-13 | Password rule violations (too short, no upper/lower, no digit, no symbol) | Form lists the rules: at least 8 characters, upper and lower case, a number, a special symbol. Exact error per rule still to check | P2 | Y | rule list `SRC` (seen on change-password form), errors `UNVERIFIED` |
| UI-AUTH-14 | Date of birth under 18 | API rejects with "Customer must be 18 years old."; UI text still to check | P2 | Y | `API` |
| UI-AUTH-15 | Over-limit lengths (first name 40, last name 20, postal code 10) | Input rejected | P3 | Y | limits `SPEC`, UI behaviour `UNVERIFIED` |
| UI-AUTH-16 | Password strength meter reacts to input | Labels: Weak, Moderate, Strong, Very Strong, Excellent | P3 | Y | labels `SRC` (change-password form); on register `UNVERIFIED` |

Note: the spec says date of birth must be 18 to 75 years ago, but the API accepted 1940-01-01 (`API`). Do not write an "over 75" UI case until the UI is checked.

### Session and password

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-AUTH-17 | Logged-in user signs out (fresh user) | Nav shows "Sign in" again | P1 | N | label `SRC`, behaviour `UNVERIFIED` |
| UI-AUTH-18 | Session survives a page refresh (fresh user) | Still logged in after reload | P2 | N | `UNVERIFIED` |
| UI-AUTH-19 | Forgot password with a registered email (fresh user) | Page title "Forgot Password", button "Set New Password"; i18n confirm text is "Your password is successfully updated!". What the flow really does still to check | P3 | N | texts `SRC`, flow `UNVERIFIED` |
| UI-AUTH-20 | Forgot password with malformed email | "Email format is invalid" | P3 | N | text `SRC`, that it shows here `UNVERIFIED` |
| UI-AUTH-21 | Change password from profile (fresh user) | "Your password is successfully updated!"; new password logs in, old one fails | P2 | N | text `SRC`, login behaviour `API` |
| UI-AUTH-22 | Change password with wrong current password, or mismatched confirmation | API: 400 "Your current password does not matches with the password." (typo is the site's) / 422 "The new password field confirmation does not match." UI text still to check | P3 | Y | `API` |

## UI: Product catalog and detail

24 cases. Confirmed from source: 9 products per page (`API`); filters for categories, brands, price range and eco-friendly; 6 sort options; search input requires 3 to 40 characters (`SRC`).

### Search, filter, sort, pagination

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-CAT-01 | Search by keyword (`hammer`, `pliers`, `saw`) | Heading "Searched for: " + term (`data-test=search-caption`, term in `search-term`); result count line "N products found for 'term'"; every name contains the term | P1 | Y | texts `SRC`, name check `UNVERIFIED` |
| UI-CAT-02 | Search with no match (`xyz123`) | "There are no products found." (`data-test=no-results`) | P2 | N | `SRC` |
| UI-CAT-03 | Reset search (`data-test=search-reset`) | Full list returns, caption disappears | P3 | N | button `SRC`, behaviour `UNVERIFIED` |
| UI-CAT-04 | Search is case-insensitive (`HAMMER` vs `hammer`) | Same result count | P3 | Y | `API` (both 6), UI `UNVERIFIED` |
| UI-CAT-05 | Filter by one category (Hammer, Pliers, Screwdriver) | Only that category's products | P1 | Y | `API` filter, UI `UNVERIFIED` |
| UI-CAT-06 | Check a parent category (Hand Tools) | Sub-categories get checked too | P2 | N | `UNVERIFIED` |
| UI-CAT-07 | Filter by brand | Only that brand's products | P2 | Y | `API` filter, UI `UNVERIFIED` |
| UI-CAT-08 | Category + brand filter together | Results satisfy both | P2 | N | `UNVERIFIED` |
| UI-CAT-09 | Price range slider (e.g. 10 to 50) | Every price within the range | P2 | Y | `API` (`between=price,10,50`: 29 items, all in range), slider `UNVERIFIED` |
| UI-CAT-10 | "Show only eco-friendly products" (`data-test=eco-friendly-filter`) | Only eco-friendly products; the eco badge is behind a feature switch in code, so check before asserting it | P3 | N | `SRC` |
| UI-CAT-11 | Sort "Name (A - Z)" / "Name (Z - A)" | Names in order | P1 | Y | labels `SRC`, order `API` |
| UI-CAT-12 | Sort "Price (Low - High)" / "Price (High - Low)" | Prices in order | P1 | Y | labels `SRC`, order `API` |
| UI-CAT-13 | Pagination: page 2, then next/previous | Different products, active page moves | P2 | N | `UNVERIFIED` |
| UI-CAT-14 | Filter result count equals API total (hybrid) | UI count = `GET /products?by_category=` total | P3 | N | `UNVERIFIED` |
| UI-CAT-15 | Search with fewer than 3 characters (`ab`) | Search is not submitted (form invalid); what the user sees still to check | P3 | N | rule `SRC`, display `UNVERIFIED` |
| UI-CAT-16 | Sort "CO₂ Rating (A - E)" / "(E - A)" | Products ordered by `co2_rating` | P3 | Y | labels `SRC`, order `UNVERIFIED` |

### Product detail

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-PRD-01 | Open a product from the grid | Detail name and price equal the card's values (kept in scenario state) | P1 | N | `UNVERIFIED` |
| UI-PRD-02 | Detail shows category, brand, description, image | All visible, non-empty | P2 | N | fields exist `API`, display `UNVERIFIED` |
| UI-PRD-03 | Increase / decrease quantity | Changes by 1; minimum 1 | P2 | N | default 1 `SRC`, min `UNVERIFIED` |
| UI-PRD-04 | Quantity above 99 | Value capped at 99 and warning "You can order at most 99 of this product." | P3 | Y | `SRC` |
| UI-PRD-05 | Out-of-stock product | "Out of stock" label; whether Add to cart is disabled still to check | P2 | N | label `SRC`, button `UNVERIFIED` |
| UI-PRD-06 | Related products section | "Related products" lists others, not the product itself | P3 | N | title `SRC`, exclusion `API` |
| UI-PRD-07 | Rental product (Rentals menu) | "Duration" slider from 1 to 10 instead of quantity; cart shows "Item for rent, price per hour" | P3 | N | `SRC` |
| UI-PRD-08 | Compare products (compare toggle on cards) | "Product Comparison" page lists the picked products; empty state "No products selected for comparison. Add products from the overview page." | P3 | N | texts `SRC`, flow `UNVERIFIED` |

## UI: Cart and checkout

22 cases, the main scenario state practice area: a `CartState` will carry product names, prices and totals between pages. Checkout steps are Cart, Sign in, Billing Address, Payment; payment methods are Bank Transfer, Cash on Delivery, Credit Card, Buy Now Pay Later, Gift Card (`SRC`).

The cart shows Subtotal, Discount and Total, and the code has an eco discount. So Total may differ from the sum of the lines: assert on Subtotal, or calculate the discount, after checking how it is shown (`SRC`).

### Cart

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-CART-01 | Add one product to the cart | Toast "Product added to shopping cart."; cart badge shows 1 | P1 | N | toast `SRC`, badge `UNVERIFIED` |
| UI-CART-02 | Add a product with quantity N | Cart line quantity = N, line price = unit price x N | P1 | Y | `UNVERIFIED` |
| UI-CART-03 | Add two different products | Two lines; Subtotal = sum of lines | P1 | N | `UNVERIFIED` |
| UI-CART-04 | Add the same product twice | One line, quantities added together | P2 | N | `API` (2 + 1 gave one line with 3), UI `UNVERIFIED` |
| UI-CART-05 | Change quantity in the cart | Toast "Product quantity updated."; totals recalculate | P2 | Y | toast `SRC`, totals `UNVERIFIED` |
| UI-CART-06 | Remove a line | Toast "Product deleted."; line gone | P1 | N | toast `SRC`, rest `UNVERIFIED` |
| UI-CART-07 | Remove the last line | "The cart is empty. Nothing to display." | P2 | N | `SRC` |
| UI-CART-08 | Cart persists after page reload | Same lines after refresh | P2 | N | `UNVERIFIED` |
| UI-CART-09 | Guest adds products, then logs in at the Sign in step | Cart contents kept | P2 | N | `UNVERIFIED` |

### Checkout and payment

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-CHK-01 | Logged-in customer completes checkout | After "Confirm": "Thanks for your order! Your invoice number is \<number\>." (number in `#invoice-number`) | P1 | N | `SRC` |
| UI-CHK-02 | Each payment method with valid details | Success message in `data-test=payment-success-message`; the API returns "Payment was successful" for all 5 methods | P1 | Y | `API` + `SRC`; that the UI shows the API text `UNVERIFIED` |
| UI-CHK-03 | Guest checkout ("Continue as Guest") | Needs email, first and last name (min 2 chars); then "Continuing as guest: \<first\> \<last\> (\<email\>)" | P2 | N | `SRC` |
| UI-CHK-04 | Already logged in at Sign in step | "Hello \<first\> \<last\>, you are already logged in. You can proceed to checkout." | P2 | N | `SRC` |
| UI-CHK-05 | Billing address prefilled from profile | Fields match the profile | P2 | N | `UNVERIFIED` |
| UI-CHK-06 | Required billing field empty | Field error or Proceed blocked | P2 | Y | `UNVERIFIED` |
| UI-CHK-07 | Credit card errors: bad number, bad date format, past date, bad CVV, bad name | "Invalid card number format." / "Invalid date format. Use MM/YYYY." / "Expiration date must be in the future." / "CVV must be 3 or 4 digits." / "Only letters and spaces are allowed." Card format is 0000-0000-0000-0000 | P2 | Y | `SRC` |
| UI-CHK-08 | Gift card with bad number or code | "Please enter a valid gift card number: exactly 16 letters and/or digits." / "Please enter a valid validation code: exactly 4 letters and/or digits." | P3 | Y | `SRC` |
| UI-CHK-09 | Buy Now Pay Later: 3, 6, 9 or 12 installments; none picked | Option selectable; without one: "Please select the number of monthly installments." | P3 | Y | `SRC` |
| UI-CHK-10 | Bank transfer field errors | "Bank name can only contain letters and spaces." / "Account name can contain letters, numbers, spaces, periods, apostrophes, and hyphens." / "Account number must be numeric." | P3 | Y | `SRC` |
| UI-CHK-11 | No payment method chosen | "Payment method is required." | P2 | N | `SRC` |
| UI-CHK-12 | Payment step total equals the cart total kept in `CartState` | Values match to the cent | P1 | N | `UNVERIFIED` |
| UI-CHK-13 | Order appears in My invoices; cart is empty afterwards | Invoice number from confirmation is listed; cart empty | P2 | N | `UNVERIFIED` |

## UI: Account, contact, navigation, language

19 cases. Every case that logs in or writes data (profile, favorites, messages) uses a fresh user.

### Account

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-ACC-01 | My account page | Title "My account", text "Here you can manage your profile, favorites and orders.", tiles Favorites, Profile, Invoices, Messages | P2 | N | `SRC`; title also `RUN` |
| UI-ACC-02 | Update profile (phone, city) | "Your profile is successfully updated!"; values persist after reload | P2 | N | text `SRC`, persistence `API` |
| UI-ACC-03 | Profile update with invalid data (empty first name, letters in phone) | "First name is required" / "Only numbers are allowed." | P3 | Y | texts `SRC`, that they show here `UNVERIFIED` |
| UI-ACC-04 | Add to favorites from detail page ("Add to favourites") | Toast "Product added to your favorites list."; product in My favorites | P2 | N | `SRC` |
| UI-ACC-05 | Add the same product again | Toast "Product already in your favorites list." | P3 | N | `SRC`; API 409 `API` |
| UI-ACC-06 | Remove a product from favorites | No longer listed | P2 | N | `API`, UI `UNVERIFIED` |
| UI-ACC-07 | Add to favorites while logged out | Toast "Unauthorized, can not add product to your favorite list." | P3 | N | `SRC` |
| UI-ACC-08 | Open an invoice from My invoices | Lines, total and billing address shown | P3 | N | `UNVERIFIED` |

### Contact form

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-CON-01 | Guest sends a valid message | "Thanks for your message! We will contact you shortly." | P1 | N | `SRC` |
| UI-CON-02 | Logged-in user opens the form (fresh user) | "Hello \<name\>, please fill out this form to submit your message." | P2 | N | `SRC` |
| UI-CON-03 | Subject or message empty | "Subject is required" / "Message is required". Name fields are required only in some cases in code; check on the live form | P2 | Y | `SRC` |
| UI-CON-04 | Message under 50 characters | "Message must be minimal 50 characters" (checked when the field loses focus) | P3 | N | `SRC` |
| UI-CON-05 | Attach an empty .txt file | Message sent with attachment | P3 | N | `UNVERIFIED` |
| UI-CON-06 | Attach a non-.txt file, or a non-empty .txt | "File should have a txt extension." / "File should be empty." | P3 | Y | `SRC` |
| UI-CON-07 | Message sent while logged in shows in My messages | Listed with status NEW | P3 | N | status NEW `API` (guest message), listing `UNVERIFIED` |

### Navigation and language

| ID | Scenario | Expected result | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- |
| UI-NAV-01 | Header links: Home, Contact, Sign in | Right page opens | P1 | Y | labels `SRC`, URLs `UNVERIFIED` |
| UI-NAV-02 | Categories menu: Hand Tools, Power Tools, Other, Special Tools, Rentals | Category page with only its products | P2 | Y | labels `SRC`, behaviour `UNVERIFIED` |
| UI-I18N-01 | Switch language: DE, EL, ES, FR, NL, TR (and back to EN) | Nav labels change language | P2 | Y | language list `SRC`; translated texts: read each `assets/i18n/<code>.json` |
| UI-I18N-02 | Language persists across pages | Language kept after navigating | P3 | N | `UNVERIFIED` |

## API test cases

56 cases. Unless marked otherwise, every status code and message below was observed in live calls on 2026-11-29 with freshly registered users. See [Environment notes](#environment-notes) for the `Accept` header and the REST Assured version.

Other facts the API steps must handle (`API`):

- **Token lifetime is 300 seconds** (`expires_in: 300`), so get a token per scenario.
- **`GET /users/refresh` invalidates the old token.** After a refresh only the new token works.
- **Error bodies differ by endpoint:** login uses `{"error": ...}`, most others `{"message": ...}`, validation errors map field names to message lists.

### Products, categories, brands (public)

| ID | Request | Scenario | Expected | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| API-PRD-01 | `GET /products` | First page | 200; `data` has 9 items, `current_page` 1, `per_page` 9 | P1 | N | `API` |
| API-PRD-02 | `GET /products?page=2` | Pagination | 200; `current_page` 2, ids differ from page 1 | P2 | N | `SPEC` |
| API-PRD-03 | `GET /products/{id}` | Existing product | 200; fields match the list item | P1 | N | `SPEC` |
| API-PRD-04 | `GET /products/{id}` | Unknown id | 404 `{"message":"Requested item not found"}` | P1 | N | `API` |
| API-PRD-05 | `GET /products/search?q=` | Keyword (`hammer`) | 200; `total` 6 for `hammer`; that every name contains the term is `UNVERIFIED` | P1 | Y | `API` |
| API-PRD-06 | `GET /products/search?q=HAMMER` | Case-insensitive | Same `total` as lowercase (6) | P3 | N | `API` |
| API-PRD-07 | `GET /products?by_category=` | Filter by category id | 200; every `category.id` equals the filter | P2 | Y | `SPEC` |
| API-PRD-08 | `GET /products?by_brand=` | Filter by brand id | 200; every `brand.id` equals the filter | P2 | Y | `SPEC` |
| API-PRD-09 | `GET /products?between=price,10,50` | Price range | 200; all prices within 10 to 50 (29 items at check time) | P2 | Y | `API` |
| API-PRD-10 | `GET /products?sort=` | `name,asc` / `name,desc` / `price,asc` / `price,desc` | 200; page 1 in that order | P2 | Y | `API` |
| API-PRD-11 | `GET /products?is_rental=true` | Rentals only | 200; all `is_rental` true (3 items) | P3 | N | `API` |
| API-PRD-12 | `GET /products/{id}/related` | Related products | 200; does not contain the product itself (4 items) | P3 | N | `API` |
| API-PRD-13 | `POST /products` | No token, incomplete body | 422 with field errors, not 401: the endpoint does not require auth. Never send a complete body, it would create a product on the shared site | P3 | N | `API` |
| API-CAT-01 | `GET /categories/tree` | Category tree | 200; "Hand Tools" has Hammer, Hand Saw, Wrench, Screwdriver, Pliers... | P1 | N | `API` |
| API-CAT-02 | `GET /categories/search?q=ham` | Search | 200; returns "Hammer" | P3 | Y | `API` |
| API-CAT-03 | `GET /categories/tree/{id}` | Unknown id | 404 "Requested item not found" | P3 | N | `API` |
| API-BRD-01 | `GET /brands` | List | 200; "ForgeFlex Tools", "MightyCraft Hardware" | P2 | N | `API` |
| API-BRD-02 | `GET /brands/{id}` | Unknown id | 404 "Requested item not found" | P3 | N | `API` |

### Users and auth

| ID | Request | Scenario | Expected | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| API-USR-01 | `POST /users/register` | Valid new user | 201; body has `id`, `created_at`, address; no `password` field | P1 | N | `API`, automated in `features/api/users.feature` |
| API-USR-02 | `POST /users/register` | Duplicate email | 409 `{"email":["A customer with this email address already exists."]}` | P2 | N | `API` |
| API-USR-03 | `POST /users/register` | Missing required field | 422, e.g. `first_name`: "The first name field is required." | P2 | Y | `API` (first_name); other fields `SPEC` |
| API-USR-04 | `POST /users/register` | Weak password `abc` | 422, four messages: "...must be at least 8 characters.", "...at least one uppercase and one lowercase letter.", "...at least one symbol.", "...at least one number." | P2 | Y | `API` |
| API-USR-05 | `POST /users/register` | Under 18 (dob 2015-01-01) | 422 `dob`: "Customer must be 18 years old." | P2 | N | `API` |
| API-USR-06 | `POST /users/register` | Known issues: dob 1940-01-01 (over 75) and email `abc` | Both accepted with 201, although the spec says 18 to 75 and email format. Tag `@known-issue` | P3 | Y | `API` |
| API-USR-07 | `POST /users/login` | Valid credentials (fresh user) | 200; `access_token`, `token_type` "bearer", `expires_in` 300 | P1 | N | `API` |
| API-USR-08 | `POST /users/login` | Wrong password / unknown email | 401 `{"error":"Unauthorized"}` for both | P1 | Y | `API` |
| API-USR-09 | `POST /users/login` | 4th attempt after 3 wrong passwords | 423 "Account locked, too many failed attempts. Please contact the administrator."; correct password also gets 423 | P3 | N | `API` |
| API-USR-10 | `GET /users/me` | With / without token | 200 with own email / 401 `{"message":"Unauthorized"}` | P1 | Y | `API`; with REST Assured 6 also `RUN` |
| API-USR-11 | `GET /users/refresh` | Refresh | 200 new token works; old token now 401 | P3 | N | `API` |
| API-USR-12 | `GET /users/logout` | Logout, then reuse token | 200 "Successfully logged out"; then 401 | P2 | N | `API` |
| API-USR-13 | `PUT /users/{own id}` | Update own profile | 200 `{"success":true}`; missing `address.street/city/country` gives 422 | P2 | N | `API` |
| API-USR-14 | `PUT /users/{other id}` | Update another (self-created) user | 403 "You can only update your own data." | P2 | N | `API` |
| API-USR-15 | `GET /users/{other id}` | Read another user | 404 (not 403) "You are not authorized to view this user." | P3 | N | `API` |
| API-USR-16 | `GET /users` | Customer token | 403 `{"message":"Forbidden"}`; admin token gives 200 | P3 | Y | customer `API`, admin `UNVERIFIED` |
| API-USR-17 | `POST /users/change-password` | Wrong current / mismatch / valid | 400 "Your current password does not matches with the password." / 422 "The new password field confirmation does not match." / 200 `{"success":true}`, then old password 401 | P3 | Y | `API` |

### Carts, favorites, payment, invoices, messages

| ID | Request | Scenario | Expected | Priority | DD | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| API-CRT-01 | `POST /carts` | Create cart (no auth needed) | 201 `{"id": ...}` | P1 | N | `API` |
| API-CRT-02 | `POST /carts/{id}` | Add product, quantity 2 | 200 `{"result":"item added or updated"}`; `GET /carts/{id}` shows it in `cart_items` | P1 | N | `API` |
| API-CRT-03 | `POST /carts/{id}` | Same product again (qty 1) | One line, quantity 3 | P2 | N | `API` |
| API-CRT-04 | `POST /carts/{id}` | Missing quantity / quantity 0 | 422 "The quantity field is required." / "The quantity field must be at least 1." | P2 | Y | `API` |
| API-CRT-05 | `POST /carts/{id}` | Unknown product / unknown cart | 422 "The selected product id is invalid." / 404 "Cart not found" | P2 | Y | `API` |
| API-CRT-06 | `POST /carts/{id}` | Known issue: out-of-stock product | 200, accepted. Tag `@known-issue` | P3 | N | `API` |
| API-CRT-07 | `PUT /carts/{id}/product/quantity` | Set quantity 5 | 200; cart shows 5 | P2 | N | `API` |
| API-CRT-08 | `DELETE /carts/{id}/product/{productId}` | Remove line | 204 | P2 | N | `API` |
| API-CRT-09 | `DELETE /carts/{id}` | Delete cart | 204; then `GET` 404 "Requested item not found" | P3 | N | `API` |
| API-FAV-01 | `POST /favorites` | Add favorite | 201; body has `id`, `product_id`, `user_id` | P2 | N | `API` |
| API-FAV-02 | `POST /favorites` | Same product twice | 409 "Duplicate Entry" | P3 | N | `API` |
| API-FAV-03 | `GET /favorites` | Without token | 401 | P2 | N | `API` |
| API-FAV-04 | `DELETE /favorites/{id}` | Remove | 204; list is `[]` | P3 | N | `API` |
| API-PAY-01 | `POST /payment/check` | Each of 5 methods with valid details | 200 "Payment was successful" | P1 | Y | `API` |
| API-PAY-02 | `POST /payment/check` | Credit card: empty details / past date `01/2020` | 422 field errors / "The payment details.expiration date field must be a date after today." | P2 | Y | `API` |
| API-PAY-03 | `POST /payment/check` | Known issue: unknown method `bitcoin` or empty body | 200 "Payment was successful". Tag `@known-issue` | P3 | Y | `API` |
| API-INV-01 | `POST /invoices` | Create invoice from a filled cart | **Blocked:** every billing address tried (NL/Utrecht, NL/Amsterdam, "Netherlands", DE/Berlin, US/New York) got 422 "The billing_country does not match the entered address. The city does not belong to the selected country." Copy a working payload from the browser's network tab during a UI checkout first | P1 | N | `API` (failure) |
| API-INV-02 | `POST /invoices` | Missing billing fields | 422 per field, e.g. "The billing street field is required." | P2 | Y | `API` |
| API-INV-03 | `GET /invoices` | Own invoices / no token | 200 paginated, `per_page` 15 / 401 | P2 | Y | `API` |
| API-MSG-01 | `POST /messages` | Guest message | 200 (not 201); body has `id`, `status` "NEW" | P2 | N | `API` |
| API-MSG-02 | `POST /messages` | Missing subject/message; message over 250 chars | 422 "The subject field is required." + "The message field is required." / "The message field must not be greater than 250 characters." | P3 | Y | `API` |

## Hybrid tests and data-driven candidates

Hybrid tests set up state through the API (fast, isolated) and verify it in the UI, or act in the UI and verify through the API.

| ID | Setup / action | Verification | Replaces UI steps of | Priority | Status |
| --- | --- | --- | --- | --- | --- |
| HYB-01 | API: register fresh user | UI: log in with that user | UI-AUTH-01 (isolated) | P1 | Ready; this is how UI-AUTH-01 is built (`RUN`, 2026-12-06) |
| HYB-02 | API: create cart, add 2 products | UI: cart shows both lines | UI-CART-03 | P1 | Open question: how the UI finds an API-created cart (the UI may keep the cart id in browser storage). Check before building |
| HYB-03 | API: register user, add favorite | UI: My favorites lists the product | UI-ACC-04 | P2 | Ready |
| HYB-04 | API: full order (cart + invoice) | UI: My invoices shows it | UI-CHK-13 | P2 | Blocked by API-INV-01 |
| HYB-05 | UI: update profile | API: `GET /users/me` returns new values | UI-ACC-02 | P2 | Ready |
| HYB-06 | UI: complete checkout | API: `GET /invoices` contains the invoice | UI-CHK-01 | P2 | Ready (API side verified as list call only) |
| HYB-07 | UI: send contact message while logged in | API: `GET /messages` contains it | UI-CON-07 | P3 | Unverified: a user's `GET /messages` was empty after a guest message, so whether it lists their own messages is unknown |
| HYB-08 | API: product list with a filter or sort | UI: same filter shows the same names in the same order | UI-CAT-05, UI-CAT-12 | P3 | Ready |

### Best Scenario Outline candidates

| Case | Examples columns | Pattern it teaches |
| --- | --- | --- |
| UI-AUTH-05 / 06 / 23 | email, password, field, expected error | Negative input matrix (automated) |
| UI-AUTH-12 | field, expected error | Validation texts as data |
| UI-CAT-01 | search term | Same assertion, many inputs |
| UI-CAT-11 / 12 | sort option label, field, direction | Parameterized sort assertion |
| UI-CART-02 | product, quantity | Scenario state math (price x qty) |
| UI-CHK-02 | payment method, details | Strategy per payment type |
| UI-CHK-07 | field, bad value, expected error | Field validation matrix |
| UI-I18N-01 | language code, expected nav label | Localization check |
| API-PRD-10 | sort param, field, direction | Same as UI-CAT-12, API side |
| API-PAY-01 | method, details JSON | Request body builder per type |

## Implementation order

The framework architecture is complete (2026-12-06): config and secrets, thread-local driver with fixed browser language, BasePage, logging, Allure with failure screenshots, PicoContainer with per-scenario state objects (`UserState`, `ApiState`; changed from a generic ScenarioContext on 2026-12-14), parallel execution, and the API layer (REST Assured client, user models, API-backed user setup). From here on, waves add only pages, steps and features. Before writing each scenario, open the live page and turn its `UNVERIFIED` parts into `SRC`/`RUN`/`API` (or fix them) in this file.

1. **Wave 1, first cases:** UI-AUTH-04, UI-AUTH-01 (fresh user via API), UI-NAV-01, UI-CAT-01, UI-CON-01. API-USR-01 is already automated.
2. **Wave 2, rest of the simple tiers:** remaining simple UI cases, incl. first Scenario Outlines (UI-AUTH-05, 06, UI-I18N-01), and the simple API cases (products, categories, brands, payment check).
3. **Wave 3, medium UI and API:** registration through the UI (UI-AUTH-10 to 16), catalog sort/filter, cart and account cases; token-based API cases and carts.
4. **Wave 4, complex UI:** checkout and payment (UI-CHK-01, 02, 07, 11, 12), then the rest.
5. **Wave 5, complex API and hybrid:** token lifecycle cases, then HYB-03, 05, 06. API-INV-01 and HYB-04 once the invoice payload is solved.
6. **Then CI:** GitHub Actions on every pull request, required to pass before merging.

We don't need to automate every case. Whatever is left after a wave is free practice.

### Open questions

- [ ] API-INV-01: which billing address passes the country/city check? Capture the request during a UI checkout.
- [ ] HYB-02: how does the UI pick up a cart created through the API?
- [ ] Duplicate email on register: which text does the UI show (i18n or API)?
- [ ] How long does the 3-attempt account lock last? Does `customer@` ever unlock?
- [x] Admin account `admin@practicesoftwaretesting.com` / `welcome01`: works (2026-12-07), lands on `/admin/dashboard`.

### Sources

- UI texts: [assets/i18n/en.json](https://practicesoftwaretesting.com/assets/i18n/en.json) and the site's Angular JS bundle (read 2026-11-29 and 2026-12-06).
- API: [OpenAPI spec](https://api.practicesoftwaretesting.com/docs?api-docs.json) and live calls with self-registered test users (2026-11-29 to 2026-12-06).
- Locators and `RUN` results: live Selenium runs of this framework (2026-12-01 to 2026-12-06).
