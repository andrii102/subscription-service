package dre.subscriptionservice.client;

import dre.subscriptionservice.dto.CreateInvoiceRequest;
import dre.subscriptionservice.dto.InvoiceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "billing-service", url = "${BILLING_SERVICE_URL:http://billing-service:8082}", configuration = FeignConfig.class)
public interface BillingServiceClient {

    @PostMapping("/api/invoices")
    InvoiceDTO createInvoice(CreateInvoiceRequest request);

}
