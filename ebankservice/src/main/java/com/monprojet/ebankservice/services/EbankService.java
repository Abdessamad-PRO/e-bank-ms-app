package com.monprojet.ebankservice.services;

import com.monprojet.ebankservice.entities.BankAccount;
import com.monprojet.ebankservice.feign.CustomerRestClient;
import com.monprojet.ebankservice.model.Customer;
import com.monprojet.ebankservice.repository.BankAccountRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {
    private BankAccountRepository accountRepository;
    private CustomerRestClient customerRestClient;
    public EbankService(BankAccountRepository accountRepository, CustomerRestClient customerRestClient){
        this.accountRepository = accountRepository;
        this.customerRestClient = customerRestClient;
    }
    public List<BankAccount> getAllBankAccounts(){
        return accountRepository.findAll();
    }
    public BankAccount save(BankAccount account){
        try {
            Customer customer = customerRestClient.getCustomerById(account.getCustomerId());
            account.setId(UUID.randomUUID().toString());
            account.setCreatedAt(new Date());
            return accountRepository.save(account);
        }catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    public BankAccount getBankAccountById(String id){
        BankAccount bankAccount = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        bankAccount.setCustomer(customerRestClient.getCustomerById(bankAccount.getCustomerId()));
        return bankAccount;
    }

}
