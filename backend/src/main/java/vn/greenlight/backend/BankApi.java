package vn.greenlight.backend;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class BankApi {
    record Create(String bank_code, String bank_owner, String bank_account) {}
    record AccountId(UUID id) {}

    private final Accounts accounts;
    private final BankAccounts banks;

    BankApi(Accounts accounts, BankAccounts banks) {
        this.accounts = accounts;
        this.banks = banks;
    }

    @GetMapping("/config/banks")
    Map<String, Object> catalog() {
        var list = banks.catalog().stream().map(bank -> Map.of("_id", bank.code(), "code", bank.code(),
                "name", bank.name(), "short_name", bank.code(), "logo", "")).toList();
        return MobilePayloads.ok(Map.of("list", list));
    }

    @GetMapping("/mobile/user/bank")
    Map<String, Object> list(@RequestHeader(value = "token", required = false) String token) {
        var list = banks.list(accounts.user(token).phone()).stream().map(bank -> Map.of(
                "id", bank.id(), "bank_code", bank.bankCode(), "bank_name", bank.bankName(),
                "bank_owner", bank.bankOwner(), "bank_account", "•••• " + bank.lastFour(),
                "log", "", "is_default", bank.isDefault())).toList();
        return MobilePayloads.ok(Map.of("data", list));
    }

    @PostMapping("/mobile/user/add_bank")
    Map<String, Object> add(@RequestHeader(value = "token", required = false) String token, @RequestBody Create request) {
        banks.add(accounts.verifiedUser(token).phone(), clean(request.bank_code()).toUpperCase(Locale.ROOT),
                clean(request.bank_owner()), clean(request.bank_account()));
        return MobilePayloads.ok(Map.of());
    }

    @PostMapping("/mobile/user/default_bank_account")
    Map<String, Object> setDefault(@RequestHeader(value = "token", required = false) String token, @RequestBody AccountId request) {
        String owner = accounts.verifiedUser(token).phone();
        ApiFailure.require(request.id() != null, "Cần mã tài khoản ngân hàng.");
        banks.setDefault(owner, request.id());
        return MobilePayloads.ok(Map.of());
    }

    @PostMapping("/mobile/user/delete_bank_account")
    Map<String, Object> delete(@RequestHeader(value = "token", required = false) String token, @RequestBody AccountId request) {
        String owner = accounts.user(token).phone();
        ApiFailure.require(request.id() != null, "Cần mã tài khoản ngân hàng.");
        banks.remove(owner, request.id());
        return MobilePayloads.ok(Map.of());
    }

    private static String clean(String value) { return value == null ? "" : value.strip(); }
}
