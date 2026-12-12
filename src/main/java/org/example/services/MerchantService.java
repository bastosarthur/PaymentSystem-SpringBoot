package org.example.services;

import org.example.dto.requests.MerchantLoginRequest;
import org.example.dto.requests.MerchantRegistRequest;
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
            throw new ResourceAlreadyRegisteredException("Error: CNPJ already registered.");
        }
        if (merchantRep.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyRegisteredException("Error: Phone already registered.");
        }
        if (merchantRep.existsByAccountNumber(request.getAccNumber())) {
            throw new ResourceAlreadyRegisteredException("Error: Account Number already registered.");
        }
        if (merchantRep.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyRegisteredException("Error: Company name already registered.");
        }
        if (merchantRep.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ResourceAlreadyRegisteredException("Error: Email already registered.");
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

    public MerchantLoginResponse merchantLogin(MerchantLoginRequest request) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Merchant tryMerchant = merchantDAO.findMerchantByEmail(session, request.getEmail());
            if (tryMerchant == null) {
                throw new BadRequestException(MerchantLoginRequest.WRONG_CREDENTIALS_MSG);
            }
            MerchantCredentials credentials = merchantDAO.merchantLogin(session, tryMerchant.getMerchantId());
            if (credentials == null || !BCrypt.checkpw(request.getPassword(), credentials.getPassword())) {
                throw new BadRequestException(MerchantLoginRequest.WRONG_CREDENTIALS_MSG);
            }

            return new MerchantLoginResponse(
                    tryMerchant.getMerchantId(), tryMerchant.getCnpj(), tryMerchant.getName(), tryMerchant.getEmail(),
                    tryMerchant.getPhone(), tryMerchant.getAccountNumber(), tryMerchant.getCreatedAt());
        }
    }
}
