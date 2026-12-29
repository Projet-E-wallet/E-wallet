package cm.blive.wallet.report;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    @GetMapping("/api/transactions")
    public List<Object> historique() {
        return List.of();
    }
}
