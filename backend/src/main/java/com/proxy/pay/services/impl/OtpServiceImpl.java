package com.proxy.pay.services.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import com.proxy.pay.config.Constantes;
import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgenceEntity;
import com.proxy.pay.entities.CompteEntity;
import com.proxy.pay.entities.InsFinEntity;
import com.proxy.pay.entities.OtpEntity;
import com.proxy.pay.entities.OtpHistEntity;
import com.proxy.pay.entities.UniteGestionEntity;
import com.proxy.pay.entities.WalletEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Mim;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.repositories.CompteRepository;
import com.proxy.pay.repositories.InsFinRepository;
import com.proxy.pay.repositories.OtpHistRepository;
import com.proxy.pay.repositories.OtpRepository;
import com.proxy.pay.repositories.WalletRepository;
import com.proxy.pay.services.MBPaymentService;
import com.proxy.pay.services.OtpService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class OtpServiceImpl implements OtpService {

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private OtpHistRepository otpHistRepository;

    @Autowired
    private InsFinRepository insFinRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private CompteRepository compteRepository;

    // @Value("${entity.name.partenaire}")
    private String entityName = "otp";

    @Autowired
    MBPaymentService mbPaymentService;

    @Transactional
    public OtpHistEntity archive(OtpEntity otpEntity) {

        // otpEntity=otpService.getOTPEntity( transaction.getTelDonneur()
        // ,transaction.getTransOTP(),onus);
        OtpHistEntity otpHist = OtpHistEntity.builder()
                .otpNo(otpEntity.getOtpNo())
                .otpCreationDateTime(otpEntity.getOtpCreationDateTime())
                .otpExpireDelaiCommun(otpEntity.getOtpExpireDelaiCommun())
                .otpExpireDelaiSpecifique(otpEntity.getOtpExpireDelaiSpecifique())
                .otpMontAutorise(otpEntity.getOtpMontAutorise())
                .otpHistStatut(Constantes.Transaction.OTP_STATUT_CODE.CONSOMME)
                // .wallet(walletDonneur)
                .build();

        otpHist = otpHistRepository.save(otpHist);
        otpHist.setWallet(otpEntity.getWallet());
        otpHistRepository.save(otpHist);
        entityManager.remove(otpEntity);

        return otpHist;
    }

    @Transactional
    public OtpEntity check(String noTelGest, String otp, boolean onus) throws MimException {

        if (otp == null || noTelGest == null || otp.equals("0000"))
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);

        if (otp.length() != OTP_LENGTH)
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_VALIDE);

        OtpEntity otpEntite = otpRepository.findFirstByOtpNoAndWallet_WalletNoTelGestion(otp, noTelGest);

        if (otpEntite == null)
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_TROUVE);

        String codeInsFin = otp.substring(0, 3);
        InsFinEntity instFin = insFinRepository.findFirstByInsFinCode(codeInsFin);

        if (instFin == null || !instFin.isInsFinBoolMillimePay())
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.INST_NON_CONFORME);

        LocalDateTime ldtNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        LocalDateTime ldtCreation = otpEntite.getOtpCreationDateTime();

        if (ldtCreation != null) {
            Long depuis = ldtCreation.until(ldtNow, ChronoUnit.MINUTES);
            if (otpEntite.getOtpExpireDelaiCommun() < depuis) {
                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_EXPIRE);

            }
        }

        return otpEntite;
    }

    @Transactional
    public OtpEntity check(String noTelGest, String otp,
            Boolean onus, Double montant,
            Boolean checkOnly) throws MimException {

        if (otp == null || noTelGest == null || otp.equals("0000"))
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);

        if (otp.length() != OTP_LENGTH)
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_VALIDE);

        OtpEntity otpEntite = otpRepository.findFirstByOtpNoAndWallet_WalletNoTelGestion(otp, noTelGest);

        if (otpEntite == null)
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_TROUVE);

        String codeInsFin = otp.substring(0, 3);
        InsFinEntity instFin = insFinRepository.findFirstByInsFinCode(codeInsFin);

        if (instFin == null || !instFin.isInsFinBoolMillimePay())
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.INST_NON_CONFORME);

        LocalDateTime ldtNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        LocalDateTime ldtCreation = otpEntite.getOtpCreationDateTime();

        if (ldtCreation != null) {
            OtpHistEntity otpHist = null;
            Long depuis = ldtCreation.until(ldtNow, ChronoUnit.MINUTES);
            if (otpEntite.getOtpExpireDelaiCommun() < depuis) {
                if (!checkOnly) {
                    otpHist = OtpHistEntity.builder()
                            .otpNo(otpEntite.getOtpNo())
                            .otpCreationDateTime(otpEntite.getOtpCreationDateTime())
                            .otpExpireDelaiCommun(otpEntite.getOtpExpireDelaiCommun())
                            .otpExpireDelaiSpecifique(otpEntite.getOtpExpireDelaiSpecifique())
                            .otpMontAutorise(otpEntite.getOtpMontAutorise())
                            .otpHistStatut(Constantes.Transaction.OTP_STATUT_CODE.CONSOMME)
                            // .wallet(walletDonneur)
                            .build();
                    otpHist = otpHistRepository.save(otpHist);
                    otpHist.setWallet(otpEntite.getWallet());
                    otpHistRepository.save(otpHist);
                    entityManager.remove(otpEntite);

                }

                throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_EXPIRE);

            }

        }
        if (otpEntite.getOtpMontAutorise().compareTo(BigDecimal.valueOf(montant)) != 0 &&
                otpEntite.getOtpMontAutorise().compareTo(BigDecimal.valueOf(999999999999.0)) != 0)
            throw new MimException("SWITCH", ExceptionConstantes.SWITCH.ERREUR_INPUT_AMOUNT);

        return otpEntite;
    }

    @Transactional
    @Override
    public OtpEntity generateOtpNominatif(
            String noTelGest,
            Double montant,
            String codeId,
            String numId,
            String nom,
            String prenom) throws MimException {
        OtpEntity otp = generate(noTelGest, montant);
        otp.setOtpBenTypePieceIdentCode(codeId);
        otp.setOtpBenPieceIdentNo(numId);
        otp.setOtpBenNom(nom);
        otp.setOtpBenPrenom(prenom);

        return otp;
    }

    @Transactional
    public OtpEntity generate(String noTelGest, Double montant) throws MimException {

        WalletEntity wallet = walletRepository.findFirstByWalletNoTelGestion(noTelGest);
        Optional<CompteEntity> opcompte = Optional.of(wallet.getCompte());
        
        CompteEntity compte = opcompte.orElseThrow(() ->  new MimException("BUSINESS",ExceptionConstantes.BUSINESS.COMPTE_NON_TROUVE));
        compte.getNiveauCompte().getNiveauCompteCode();
        String[] agentlevels = { Constantes.MILLIMES_CODE_N4, Constantes.MILLIMES_CODE_N5 };
        
        if (Arrays.asList(agentlevels).contains(compte.getNiveauCompte().getNiveauCompteCode()))
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.AGENT_GEN_OTP_ERR);

        log.info(compte.getNiveauCompte().getNiveauCompteCode());

        InsFinEntity instFin = insFinRepository.findFirstByInsFinBoolMillimePayTrue();
        if (instFin == null)
            throw new MimException("BUSINESS",ExceptionConstantes.BUSINESS.INST_EXPLOIT_NON_CONF);


        String codeInsFin = instFin.getInsFinCode(); // otp.substring(0,3);

        String otp = String.format("%s%04d", codeInsFin, Tools.getRandomNumber(1, 9999));
        OtpEntity otpEntite = otpRepository.findFirstByOtpNoAndWallet_WalletNoTelGestion(otp, noTelGest);

        while (otpEntite != null) {
            String nextOtp = String.format("%04d", Tools.getRandomNumber(1, 9999));
            otpEntite = otpRepository.findFirstByOtpNoAndWallet_WalletNoTelGestion(nextOtp, noTelGest);
        }

        if (montant == null || montant == 0.0)
            montant = Double.valueOf(999999999999.0);

        LocalDateTime ldtNow = LocalDateTime.now(ZoneId.of(Constantes.DEFAULT_TZ));

        OtpEntity otpEntite2 = OtpEntity.builder()
                .otpCreationDateTime(ldtNow)
                .otpNo(otp)
                .otpExpireDelaiCommun(15)
                .otpExpireDelaiSpecifique(20)
                .otpMontAutorise(BigDecimal.valueOf(montant))

                .build();
        otpEntite = otpRepository.save(otpEntite2);

        otpEntite.setWallet(wallet);

        return otpEntite;

    }

    private static final int OTP_LENGTH = 7;

    // Validate OTP
    private void validateOTP(String otp) throws MimException {
        if (otp == null || otp.equals("0000")) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }
        if (otp.length() != OTP_LENGTH) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_VALIDE);
        }
    }

    // Get institution from OTP code
    public InsFinEntity getInstFinFromOTP(String otp) throws MimException {
        validateOTP(otp);
        String codeInsFin = otp.substring(0, 3);
        InsFinEntity instFin = insFinRepository.findFirstByInsFinCode(codeInsFin);
        if (instFin == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.INST_NON_CONFORME);
        }
        return instFin;
    }

    // Get OTP entity and validate
    public OtpEntity getOTPEntity(String telGes, String otp, boolean onus) throws MimException {
        if (telGes == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.PARAM_OBG_NUL);
        }
        getInstFinFromOTP(otp);

        OtpEntity otpEntite = otpRepository.findFirstByOtpNoAndWallet_WalletNoTelGestion(otp, telGes);
        if (otpEntite == null) {
            throw new MimException("BUSINESS", ExceptionConstantes.BUSINESS.OTP_NON_TROUVE);
        }
        return otpEntite;
    }

    @Override
    public OtpEntity create(OtpEntity entity) throws Exception {

        return otpRepository.save(entity);
    }

    @Override
    public OtpEntity update(Long id, OtpEntity entity) throws Exception {
        // if (!otpRepository.findById(id).isPresent())
        // throw new Exception("Unable to find " + entityName + " with id " + id);
        // if
        // ((!otpRepository.findById(id).get().getOtpCode().equals(entity.getOtpCode()))
        // &&
        // !otpRepository.findByOtpCode(entity.getOtpCode()).isEmpty() )
        // throw new Exception("Code " +entity.getOtpCode()+" dupliqué "); //+
        // entityName);

        entity.setOtpId(id);
        return otpRepository.save(entity);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!otpRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        otpRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public boolean deleteIDS(Long[] ids) throws Exception {

        otpRepository.deleteOtpByIds(Arrays.asList(ids));
        return true;

    }

    @Override
    public OtpEntity getOne(Long id) throws Exception {
        if (!otpRepository.findById(id).isPresent())
            throw new Exception("Unable to find " + entityName + " with id " + id);
        return otpRepository.findById(id).get();
    }

    @Override
    public List<OtpEntity> getAll() {

        List<OtpEntity> listOtp = new ArrayList<OtpEntity>();
        otpRepository.findAll().forEach(listOtp::add);
        return listOtp;
    }

    // @Override
    // public List<PPEntity> findByNomPP(String nom) {
    // return ppRepository.findByNom(nom);
    // }

    @Override
    public Page<OtpEntity> getAll(Pageable pageable) {
        Page<OtpEntity> profPage = otpRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }

}