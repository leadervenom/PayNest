# PayNest — where your Etiqa payouts land

SCSE 3203 team project. Spring Boot + Spring MVC + JSP. Etiqa staff approve a payout once, it lands
in the customer's PayNest wallet, and the customer chooses **Withdraw, Reinvest or Donate**. Every
ringgit is recorded in one ledger that compliance can reconcile.

The **Master Build Plan** is the source of truth for modules, routes, views and business rules.

## Run it

Needs JDK 21. No database is needed in Phase 1.

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Open **http://localhost:8081**. On the login page, click a demo account, or log in with its email
and the shared demo password **`demo1234`**.

| Account | Role | Lands on |
|---|---|---|
| aminah@demo.my | Customer | `/wallet` |
| daniel@demo.my | Customer | `/wallet` |
| farid@demo.my | Officer (maker) | `/officer/dashboard` |
| sara@demo.my | Officer (checker) | `/officer/dashboard` |
| lim@demo.my | Compliance Admin | `/admin/dashboard` |

## Who owns what

| Member | Modules | Java package (`com.paynest.paynest.…`) | JSP folders (`WEB-INF/views/…`) |
|---|---|---|---|
| A: Sai | M1 User & Access, M7 Notifications + shared layout | `common`, `user`, `notification` | `common/`, `error/`, `auth/`, `user/`, `notification/`, `admin/users/`, `admin/announcements/`, `admin/dashboard.jsp` |
| B: Heba | M2 eWallet, M4 Withdrawal | `wallet`, `withdrawal` | `wallet/`, `admin/wallets/`, `withdrawal/`, `officer/withdrawals/` |
| C: Tarin | M3 Payout, M8 Compliance | `payout`, `compliance` | `payout/`, `officer/dashboard.jsp`, `compliance/` |
| D: Abdelrahman | M5 Reinvestment, M6 Donation | `reinvest`, `donation` | `reinvest/`, `policy/`, `admin/products/`, `donation/`, `admin/charities/` |

Inside your package: `controller/`, `service/`, `model/` (`dao/` arrives in Phase 2).

## How to build a page (Phase 1)

1. **Model:** write the real class with the fields from the plan's data model, e.g. `payout/model/Payout.java`.
   Money is `BigDecimal`, and dates are `LocalDateTime` or `LocalDate`.
2. **Service:** an interface plus an `Impl` that returns demo data, e.g. `PayoutService` and `PayoutServiceImpl`.
   Put shared demo records in `common/demo/DemoData.java`, in your own section.
3. **Controller:** `@GetMapping` puts objects in the `Model` and returns the view name.
   `@PostMapping` saves nothing in Phase 1: it adds a flash message and redirects (post, redirect, get):
   ```java
   ra.addFlashAttribute("success", "Payout PN-PO-000123 submitted for approval");
   return "redirect:/officer/payouts/PN-PO-000123";
   ```
4. **JSP:** copy `WEB-INF/views/common/_template.jsp`, then set `pageTitle`, `activeMenu`
   and your role's sidebar.
5. In Phase 2 only the service `Impl` changes, to call a DAO. Controllers, JSPs and URLs stay the same.

### JSP helpers (always use these)

| Need | Write | Shows |
|---|---|---|
| Money | `<pn:money value="${p.amount}"/>` | `RM 1,234.50` |
| Date/time | `<pn:date value="${p.createdAt}"/>` | `26 Oct 2026, 11:34 PM` |
| Status badge | `<pn:status value="${p.status}"/>` | coloured badge (colours fixed in `StatusStyle`) |
| Link | `href="${ctx}/officer/payouts"` | never `href="#"` |
| Flash message | `<%@ include file="/WEB-INF/views/common/flash.jspf" %>` | green or red alert |
| Masked NRIC / account | `Mask.nric(...)`, `Mask.account(...)` in your model getter | `******-**-1234`, `****5678` |

The CSS lives only in `static/css/paynest.css`. Use Bootstrap classes plus the `pn-` classes there;
don't write `<style>` blocks or inline styles.

**Colour theme: Etiqa palette.** The tokens are at the top of `paynest.css`.

| Colour | Hex | Used for |
|---|---|---|
| Yellow | `#FCB900` | primary buttons (`btn-primary`), the active menu item, brand accents |
| Blue | `#1959A5` | links and secondary buttons (`btn-outline-secondary`) |
| Text | `#1A1A1A` | headings and body |
| Muted grey | `#6B7280` | helper text |
| Card grey | `#F7F8FA` | cards, on a white `#FFFFFF` page |
| Border | `#E5E7EB` | input outlines, dividers |
| Success | `#16A34A` | success messages |
| Error | `#DC2626` | error messages |

Yellow is a background only. Put dark text on it, never white, and never use yellow text on white.
Each screen has one yellow primary button, on the right. The font is Inter, served locally.

### Sidebar keys (`activeMenu`)

- **Customer:** `wallet`, `transactions`, `payouts`, `withdraw`, `bank-accounts`, `reinvest`, `policies`, `donate`, `notifications`, `profile`
- **Officer:** `dashboard`, `payouts`, `approvals`, `withdrawals`, `reconciliation`, `cases`, `notifications`, `profile`
- **Admin:** `dashboard`, `users`, `wallets`, `products`, `charities`, `announcements`, `reconciliation`, `unclaimed`, `audit-log`, `reports`, `profile`

The sidebars already link to every route in the plan. Build the page each link points to; don't
edit the sidebar files.

### Placeholder home pages

`common/web/PlaceholderController` serves temporary pages for `/wallet` (Heba), `/officer/dashboard`
(Tarin) and `/admin/dashboard` (Sai). **When you add your real controller for one of these URLs,
delete that method in the same pull request.** Otherwise the app fails to start with "Ambiguous mapping".

## Integration contracts (never break)

| Service | Owner | Used for |
|---|---|---|
| `wallet.service.WalletService`: `credit`, `debit`, `getBalance` | Heba | the **only** way money moves |
| `notification.service.NotificationService`: `notify(userId, title, message, link)` | Sai | telling a user something |
| `compliance.service.AuditService`: `log(actorId, action, entityType, entityId, details)` | Tarin | every state change |

`WalletServiceImpl` and `AuditServiceImpl` are skeleton placeholders. Their owners replace the bodies.

## Security in Phase 1

`common/filter/AuthFilter` already checks every request on the server:

- No session: redirected to `/login`.
- `/officer/**` is OFFICER only, and `/admin/**` is ADMIN only.
- `/compliance/unclaimed`, `/compliance/audit-log` and `/compliance/reports` are ADMIN only. The rest of `/compliance/**` is open to OFFICER and ADMIN.
- Customer pages (`/wallet`, `/withdrawals`, `/payouts`, `/reinvest`, `/donate`, …) are CUSTOMER only.
- The wrong role sees the 403 page.

Get the logged-in user in a controller with:
```java
@GetMapping("/payouts")
public String myPayouts(@SessionAttribute(CurrentUser.SESSION_KEY) CurrentUser me, Model model) { ... }
```

## Git workflow

1. `main` always runs. Nobody pushes to `main` directly.
2. Create one branch per issue: `feature/<issue#>-<short-name>`, e.g. `feature/21-payout-create-view`.
3. Make small commits that mention the issue: `#21 Add payout create form`.
4. Open a pull request with `Closes #21` in the description. Heba makes sure someone reviews it, then it's merged.
5. **Shared files** (`common/`, `paynest.css`, `pom.xml`, `application.properties`, `DemoData` outside
   your section): only Sai changes them, or you post a heads-up in the group chat first.
6. Never commit passwords. Local DB settings go in `application-local.properties`, which git ignores.

## Tech notes

- Spring Boot **4.2.0**. The plan named 3.5.x, but JSP was proven to work on 4.2, so the team kept it.
- Server port is **8081**.
- Bootstrap 5.3 and Bootstrap Icons are served from `static/vendor/`, so the demo works without Wi-Fi.
