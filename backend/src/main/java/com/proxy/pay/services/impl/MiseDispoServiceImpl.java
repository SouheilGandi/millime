package com.proxy.pay.services.impl;

import java.time.LocalDate;
import java.util.*;

import com.proxy.pay.config.ExceptionConstantes;
import com.proxy.pay.entities.AgenceEntity;
import com.proxy.pay.entities.AgentEntity;
import com.proxy.pay.entities.MiseDispoEntity;
import com.proxy.pay.entities.MiseDispoHistEntity;
import com.proxy.pay.entities.RoleEntity;
import com.proxy.pay.entities.TransactionEntity;
import com.proxy.pay.exception.MimException;
import com.proxy.pay.helpers.Tools;
import com.proxy.pay.repositories.MiseDispoRepository;
import com.proxy.pay.repositories.MiseDispoHistRepository;

import com.proxy.pay.services.MiseDispoService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MiseDispoServiceImpl implements MiseDispoService {

    @Autowired
    private MiseDispoRepository miseDispoRepository;

    @Autowired
    private MiseDispoHistRepository miseDispoHistRepository;
    private String entityName = "miseDispo";

    @Override
    public MiseDispoEntity create(MiseDispoEntity e) throws Exception {

        // if (!miseDispoRepository.findByMiseDispoCode(e.getMiseDispoCode()).isEmpty())
        // throw new MimException("CRUD",
        // ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE, entityName, e.getMiseDispoCode()
        // );

        return miseDispoRepository.save(e);
    }

    @Override
    public MiseDispoEntity update(Long id, MiseDispoEntity e) throws Exception {
        if (!miseDispoRepository.findById(id).isPresent()) {

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        }

        // if
        // ((!miseDispoRepository.findById(id).get().getMiseDispoCode().equals(e.getMiseDispoCode()))
        // &&
        // !miseDispoRepository.findByMiseDispoCode(e.getMiseDispoCode()).isEmpty() )

        // throw new MimException("CRUD",
        // ExceptionConstantes.CRUD.ENTITE_DUPLIQUEE,entityName,e.getMiseDispoCode() );

        e.setMiseDispoId(id);
        return miseDispoRepository.save(e);
    }

    @Override
    public boolean delete(Long id) throws Exception {
        try {
        if (!miseDispoRepository.findById(id).isPresent())

            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE, entityName,
                    id.toString());

        miseDispoRepository.deleteById(id);
        return true;
        } catch (DataIntegrityViolationException e) {
            // Catch constraint violation and throw MimException with CRUD 3
            throw new MimException("CRUD", 3);
        }
    }

    @Override
    public MiseDispoEntity getOne(Long id) throws Exception {
        if (!miseDispoRepository.findById(id).isPresent())
            throw new MimException("CRUD",
                    ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE,
                    entityName,
                    id.toString());
        return miseDispoRepository.findById(id).get();
    }

    @Override
    public List<MiseDispoEntity> getAll() {

        List<MiseDispoEntity> listMiseDispo = new ArrayList<MiseDispoEntity>();
        miseDispoRepository.findAll().forEach(listMiseDispo::add);
        return listMiseDispo;
    }

    @Override
    public Page<MiseDispoEntity> getAll(Pageable pageable) {
        Page<MiseDispoEntity> profPage = miseDispoRepository.findAll(pageable);
        return new PageImpl<>(profPage.getContent(), pageable, profPage.getTotalElements());
    }


    @Override
    public MiseDispoEntity createMiseDispoFromTrans(TransactionEntity trans,RoleEntity operateur) {

        String miseDispoOtp=Tools.generateMiseadispOTP(trans.getTransMontNominal().floatValue(),LocalDate.now());

        String typePieceIdentDoCode= trans.getTypePieceIdentDoPassCode(); 
        String miseDispoDoPieceIdentNo=trans.getTransDoPassPieceIdentNo();
        String miseDispoDoNom=trans.getTransDoPassNom()+trans.getTransDoPassPrenom();

        // Double miseDispoMontant=trans.getTransMontNominal().floatValue(); 
        String deviseCodeNum=trans.getDeviseCodeNum();

        String typePieceIdentBenCode=trans.getTypePieceIdentBenPassCode();
        String miseDispoBenPieceIdentNo=trans.getTransBenPassPieceIdentNo();
        String miseDispoBenNom=trans.getTransBenPassNom()+trans.getTransBenPassPrenom();
        String miseDispoBenNoMobile=trans.getTransBenClientTelMobileNo();
        String miseDispoDoNoMobile=trans.getTransDoClientTelMobileno();
        AgenceEntity agence=operateur.getUniteGestion()!=null? operateur.getUniteGestion().getAgence():null;
        AgentEntity agent=operateur.getAgentPai()!=null?operateur.getAgentPai():null;


        MiseDispoEntity msadsp= MiseDispoEntity.builder()
                .agenceEmisInsFinCode(agence!=null?agence.getAgenceCodeEtabPai():null)
                .transRefEmis(trans.getTransRef())                
                .miseDispoOtp(miseDispoOtp)
                .miseDispoEmisDate(LocalDate.now())
                .miseDispoEmisCanal(agence==null?"T":"CE")

                .typePieceIdentDoCode(typePieceIdentDoCode)
                .miseDispoDoPieceIdentNo(miseDispoDoPieceIdentNo)
                .miseDispoDoNom(miseDispoDoNom)
                .miseDispoDoNoMobile(miseDispoDoNoMobile)
                .miseDispoMontant(trans.getTransMontNominal())
                .deviseCodeNum(deviseCodeNum)
                .typePieceIdentBenCode(typePieceIdentBenCode)
                .miseDispoBenPieceIdentNo(miseDispoBenPieceIdentNo)
                .miseDispoBenNoMobile(miseDispoBenNoMobile)
                .miseDispoBenNom(miseDispoBenNom)
                .sysDate(LocalDate.now())
                .build();

        msadsp= miseDispoRepository.save(msadsp);
        msadsp.setTransEmis(trans);
        msadsp.setAgenceEmis(agence);
        msadsp.setAgentPaiEmis(agent);



        return msadsp;
        
    }

    @Override
    public MiseDispoEntity getBycode(String otp) throws MimException {
        // TODO Auto-generated method stub
        return miseDispoRepository.findFirstByMiseDispoOtp(otp).orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
    }



    @Override
    public MiseDispoHistEntity archiveMiseDispoFromTrans(MiseDispoEntity miseDispo) {

        MiseDispoHistEntity miseDispoHist= MiseDispoHistEntity.builder()
               // .miseDispoIdFk(miseDispo.getMiseDispoId())
                .miseDispoHistOtp(miseDispo.getMiseDispoOtp())
                .miseDispoHistEmisCanal(miseDispo.getMiseDispoEmisCanal())
                .miseDispoHistEmisDate(miseDispo.getMiseDispoEmisDate() )
                .agenceEmisInsFinCode(miseDispo.getAgenceEmisInsFinCode())
                .agentPaiEmisInsFinCode(miseDispo.getAgentPaiEmisInsFinCode())
                .transRefEmis(miseDispo.getTransRefEmis())
                .typePieceIdentDoCode(miseDispo.getTypePieceIdentDoCode())
                .miseDispoHistDoPieceIdentNo(miseDispo.getMiseDispoDoPieceIdentNo())
                .miseDispoHistDoNom(miseDispo.getMiseDispoDoNom())
                .miseDispoHistDoNoMobile(miseDispo.getMiseDispoDoNoMobile())
                .miseDispoHistMontant(miseDispo.getMiseDispoMontant())
                .deviseCodeNum(miseDispo.getDeviseCodeNum())
                .typePieceIdentBenCode(miseDispo.getTypePieceIdentBenCode())
                .miseDispoHistBenPieceIdentNo(miseDispo.getMiseDispoBenPieceIdentNo())
                .miseDispoHistBenNom(miseDispo.getMiseDispoBenNom())
                .miseDispoHistBenNoMobile(miseDispo.getMiseDispoBenNoMobile())
                .miseDispoHistRecuCanal(miseDispo.getMiseDispoRecuCanal())
                .miseDispoHistRecuDate(miseDispo.getMiseDispoRecuDate() )
                .agenceRecuInsFinCode(miseDispo.getAgenceRecuInsFinCode())
                .agentPaiRecuInsFinCode(miseDispo.getAgentPaiRecuInsFinCode())
                .miseDispoHistRecuBoolBen(miseDispo.getMiseDispoRecuBoolBen())
                .transRefRecu(miseDispo.getTransRefRecu())
                // .sysUser(miseDispo.getSysUser())
                // .sysAction(miseDispo.getSysAction())
                // .sysAdresseIp(miseDispo.getSysAdresseIp())
                // .sysDate(miseDispo.getSysDate())
                .build();
        miseDispoHistRepository.save(miseDispoHist);
        miseDispoRepository.delete(miseDispo);

        return miseDispoHist;
        
        
    }

    @Transactional
    @Override
    public MiseDispoEntity populateMiseDispoFromTrans(TransactionEntity trans,RoleEntity operateur) throws MimException {
        
        MiseDispoEntity  msaRetrait= miseDispoRepository.findFirstByMiseDispoOtp(trans.getTransJetonEmisNo()).orElseThrow(()-> new MimException("CRUD",ExceptionConstantes.CRUD.ENTITE_NON_TROUVEE));
          

        AgenceEntity agence=operateur.getUniteGestion().getAgence();
     
        msaRetrait.setAgenceRecuInsFinCode(agence.getAgenceCodeEtabPai());
        msaRetrait.setTransRefRecu(trans.getTransRef())   ;             
       
        msaRetrait.setMiseDispoRecuDate(LocalDate.now());
        msaRetrait.setMiseDispoRecuCanal(agence==null?"T":"CE");
    
        msaRetrait.setMiseDispoRecuBoolBen("BEN");

        msaRetrait= miseDispoRepository.save(msaRetrait);
        msaRetrait.setTransEmis(trans);
        msaRetrait.setAgenceEmis(agence);

       
       
        //.sysDate(LocalDate.now())
        //.build();


        return msaRetrait;
    }
    
}