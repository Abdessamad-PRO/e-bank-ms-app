package com.monprojet.ebankservice.feign;

import com.monprojet.ebankservice.model.Customer;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customerservice")
public interface CustomerRestClient {

    @GetMapping("/customers/{id]")
    Customer getCustomerById(@PathVariable Long id);
}
