package org.example.services;

import org.example.dto.requests.MerchantLoginRequest;
import org.example.dto.requests.MerchantRegistRequest;
import org.example.dto.responses.MerchantLoginResponse;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import org.example.*;
import org.mindrot.jbcrypt.BCrypt;
import org.example.repositories.*;
import org.example.exceptions.*;
import org.example.entities.*;

@Service
public class MerchantService {

    private final MerchantRepository merchantDAO;

    public MerchantService(MerchantRepository merchantDAO) {
        this.merchantDAO = merchantDAO;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("MerchantService has been initialized successfully.");
    }

    public void registerMerchant(MerchantRegistRequest request) {

        Merchant merchant = new Merchant(request.getCnpj(), request.getName(), request.getEmail(),
                request.getPhone(), request.getAccNumber());
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Merchant tryMerchant = merchantDAO.findMerchantByCnpj(session, request.getCnpj());
            if (tryMerchant != null) {
                throw new ResourceAlreadyRegisteredException("Error. CNPJ already registered.");
            }
            Transaction transaction = session.beginTransaction();
            try {
                merchantDAO.persistMerchant(session, merchant);
                session.flush();
                MerchantCredentials credentials = new MerchantCredentials(merchant.getMerchantId(), hashedPassword);
                MerchantAccount merchantAccount = new MerchantAccount(merchant);
                merchantDAO.persistMerchantCredentials(session, credentials);
                merchantDAO.persistMerchantAccount(session, merchantAccount);
                transaction.commit();
            } catch (org.hibernate.exception.ConstraintViolationException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                if (exception.getConstraintName() != null) {
                    String constraint = exception.getConstraintName().toLowerCase();
                    if (constraint.contains("unique_account_number")) {
                        throw new ResourceAlreadyRegisteredException("Error. Account number already registered.");
                    }
                    if (constraint.contains("unique_merchant_email")) {
                        throw new ResourceAlreadyRegisteredException("Error. Email already registered.");
                    }
                    if (constraint.contains("unique_merchant_name")) {
                        throw new ResourceAlreadyRegisteredException("Error. Company name already registered.");
                    }
                    if (constraint.contains("unique_merchant_phone")) {
                        throw new ResourceAlreadyRegisteredException("Error. Phone already registered.");
                    }
                    if (constraint.contains("unique_merchant_cnpj")) {
                        throw new ResourceAlreadyRegisteredException("Error. CNPJ already registered.");
                    }
                }
                throw exception;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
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
