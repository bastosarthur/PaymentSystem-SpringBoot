package org.example.services;

import org.example.dto.requests.MerchantLoginRequest;
import org.example.dto.requests.MerchantRegistRequest;
import org.example.dto.requests.MerchantUpdateRequest;
import org.example.dto.responses.MerchantLoginResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import org.example.*;
import org.mindrot.jbcrypt.BCrypt;
import org.example.repositories.*;
import org.example.exceptions.*;
import org.example.entities.*;

@Service
public class MerchantService {

    private final MerchantRepository merchantRep;
    private final MerchantCredentialsRepository merchantCredRep;
    private final MerchantAccountRepository merchantAccRep;

    public MerchantService(MerchantRepository merchantRep, MerchantCredentialsRepository merchantCredRep,
                           MerchantAccountRepository merchantAccRep) {
        this.merchantRep = merchantRep;
        this.merchantCredRep = merchantCredRep;
        this.merchantAccRep = merchantAccRep;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("MerchantService has been initialized successfully.");
    }

    @Transactional
    public void registerMerchant(MerchantRegistRequest request) {

        if (merchantRep.existsByCnpj(request.getCnpj())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.CNPJ_ALREADY_REGISTERED);
        }
        if (merchantRep.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
        }
        if (merchantRep.existsByAccountNumber(request.getAccNumber())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.ACCOUNT_ALREADY_REGISTERED);
        }
        if (merchantRep.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.COMPANY_NAME_ALREADY_REGISTERED);
        }
        if (merchantRep.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
        }

        Merchant merchant = new Merchant(request.getCnpj(), request.getName(), request.getEmail(),
                request.getPhone(), request.getAccNumber());
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());

        merchantRep.save(merchant);

        MerchantCredentials credentials = new MerchantCredentials(merchant.getMerchantId(), hashedPassword);
        MerchantAccount merchantAccount = new MerchantAccount(merchant);

        merchantCredRep.save(credentials);
        merchantAccRep.save(merchantAccount);
    }

    @Transactional(readOnly = true)
    public MerchantLoginResponse merchantLogin(MerchantLoginRequest request) {

        Merchant tryMerchant = merchantRep.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        MerchantCredentials credentials = merchantCredRep.findById(tryMerchant.getMerchantId())
                .orElseThrow(InvalidCredentialsException::new);

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new MerchantLoginResponse(
                tryMerchant.getMerchantId(), tryMerchant.getCnpj(), tryMerchant.getName(), tryMerchant.getEmail(),
                tryMerchant.getPhone(), tryMerchant.getAccountNumber(), tryMerchant.getCreatedAt());

    }

    @Transactional
    public void updateMerchant(MerchantUpdateRequest request) {

        Merchant tryMerchant = merchantRep.findById(request.getMerchantId())
                .orElseThrow(InvalidCredentialsException::new);
        MerchantCredentials credentials = merchantCredRep.findById(request.getMerchantId())
                .orElseThrow(InvalidCredentialsException::new);

        if (!BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
            throw new InvalidCredentialsException();
        }

        if (request.getName() != null) {
            if (merchantRep.existsByNameIgnoreCase(request.getName())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.COMPANY_NAME_ALREADY_REGISTERED);
            }
            tryMerchant.setName(request.getName());
        }
        if (request.getCnpj() != null) {
            if (merchantRep.existsByCnpj(request.getCnpj())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.CNPJ_ALREADY_REGISTERED);
            }
            tryMerchant.setCnpj(request.getCnpj());
        }
        if (request.getEmail() != null) {
            if (merchantRep.existsByEmailIgnoreCase(request.getEmail())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.EMAIL_ALREADY_REGISTERED);
            }
            tryMerchant.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            if (merchantRep.existsByPhone(request.getPhone())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.PHONE_ALREADY_REGISTERED);
            }
            tryMerchant.setPhone(request.getPhone());
        }

        if (request.getAccountNumber() != null) {
            if (merchantRep.existsByAccountNumber(request.getAccountNumber())) {
                throw new ResourceAlreadyRegisteredException(ErrorMessages.ACCOUNT_ALREADY_REGISTERED);
            }
            tryMerchant.setAccountNumber(request.getAccountNumber());
        }
        if (request.getNewPassword() != null) {
            String hashedPassword = BCrypt.hashpw(request.getNewPassword(), BCrypt.gensalt());
            credentials.setPassword(hashedPassword);
        }
    }
}
