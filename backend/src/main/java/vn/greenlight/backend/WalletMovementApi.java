package vn.greenlight.backend;

import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile")
class WalletMovementApi {
    record Movement(long total, UUID id, UUID request_id) {}

    private final Accounts accounts;
    private final WalletMovements wallet;

    WalletMovementApi(Accounts accounts, WalletMovements wallet) {
        this.accounts = accounts;
        this.wallet = wallet;
    }

    @PostMapping("/user/deposit_demo")
    Map<String, Object> deposit(@RequestHeader(value = "token", required = false) String token, @RequestBody Movement input) {
        var user = accounts.verifiedUser(token);
        accounts.checkDemo();
        return result(wallet.move(user.phone(), WalletMovements.Kind.DEPOSIT, input.total(), null, input.request_id()));
    }

    @PostMapping("/withdraw/add")
    Map<String, Object> withdraw(@RequestHeader(value = "token", required = false) String token, @RequestBody Movement input) {
        var user = accounts.verifiedUser(token);
        accounts.checkDemo();
        return result(wallet.move(user.phone(), WalletMovements.Kind.WITHDRAWAL, input.total(), input.id(), input.request_id()));
    }

    private static Map<String, Object> result(long balance) {
        return MobilePayloads.ok(Map.of("data", Map.of("vnd", balance)));
    }
}
