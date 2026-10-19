package com.monprojet.ebankservice.services;

import com.monprojet.ebankservice.entities.BankAccount;
import com.monprojet.ebankservice.repository.BankAccountRepository;
import com.netflix.discovery.provider.Serializer;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {
    private BankAccountRepository accountRepository;

    public EbankService(BankAccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }
    public List<BankAccount> getAllBankAccounts(){
        return accountRepository.findAll();
    }
    public BankAccount save(BankAccount account){
        account.setId(UUID.randomUUID().toString());
        account.setCreatedAt(new Date());
        return accountRepository.save(account);
    }

    public BankAccount getBankAccountById(String id){
        return accountRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Account not found"));
    }

}
