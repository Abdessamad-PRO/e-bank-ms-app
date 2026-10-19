package com.monprojet.ebankservice.services;

import com.monprojet.ebankservice.entities.BankAccount;
import com.monprojet.ebankservice.repository.BankAccountRepository;

import java.util.List;

public class EbankService {
    private BankAccountRepository accountRepository;

    public EbankService(BankAccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }
    public List<BankAccount> getAllBankAccounts(){
        return accountRepository.findAll();
    }
    public BankAccount save(BankAccount account){
        return accountRepository.save(account);
    }

    public BankAccount getBankAccountById(String id){
        return accountRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Account not found"));
    }

}
