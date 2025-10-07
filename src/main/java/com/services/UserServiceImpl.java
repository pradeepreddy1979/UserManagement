package com.services;

import com.entity.DTO.LoginFormDTO;
import com.entity.DTO.RegisterFormDTO;
import com.entity.DTO.ResetPwdFormDTO;
import com.entity.DTO.UserDTO;
import com.entity.CityEntity;
import com.entity.CountryEntity;
import com.entity.StateEntity;
import com.entity.UserEntity;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.repository.CityRepo;
import com.repository.CountryRepo;
import com.repository.StateRepo;
import com.repository.UserRepo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class UserServiceImpl implements UserService{
    @Autowired
    private CountryRepo countryRepo;
    @Autowired
    private StateRepo stateRepo;
    @Autowired
    private CityRepo cityRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private EmailService emailService;


    @Override
    public Map<Integer, String> getCountries() {

        Map<Integer,String> countryMap = new HashMap<>();

        List<CountryEntity> countriesList = countryRepo.findAll();

        countriesList.forEach(c -> {
            countryMap.put(c.getCountryId(),c.getCountryName());
        });

        return countryMap;
    }

    @Override
    public Map<Integer, String> getStates(Integer countryId) {
        Map<Integer,String>  statesMap = new HashMap<>();
       List<StateEntity> statesList = stateRepo.findByCountryId(countryId);
       statesList.forEach(s -> {
           statesMap.put(s.getStateId(),s.getStateName());
       });
        return statesMap;
    }

    @Override
    public Map<Integer, String> getCities(Integer stateId) {
        Map<Integer,String>  citiesMap = new HashMap<>();

        List<CityEntity> citiesList = cityRepo.findByStateId(stateId);
        citiesList.forEach(c -> {
            citiesMap.put(c.getCityId(), c.getCityName());
        });
        return citiesMap;
    }

    @Override
    public boolean duplicateEmailCheck(String email) {
        UserEntity byEmail = userRepo.findByEmail(email);
        if(byEmail != null) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean saveUser(RegisterFormDTO regFormDTO) {

        UserEntity userEntity = new UserEntity();

        BeanUtils.copyProperties(regFormDTO, userEntity);
        CountryEntity country =  countryRepo.findById(regFormDTO.getCountryId()).orElse(null);
        userEntity.setCountry(country);
        StateEntity state = stateRepo.findById(regFormDTO.getStateId()).orElse(null);

        CityEntity city = cityRepo.findById(regFormDTO.getCityId()).orElse(null);
        userEntity.setCity(city);

        String randomPwd = generateRandomPwd();

        userEntity.setPwd(randomPwd);
        userEntity.setPwdUpdated("No");

        UserEntity savedUser = userRepo.save(userEntity);

        if (null != savedUser.getUserId()) {
                String subject = "Your Account created";
                String body ="Your password to Login" + randomPwd;
                String to = regFormDTO.getEmail();

                emailService.sendEmail(subject, body, to);
                return true;
        }



        return false;
    }

    @Override
    public UserDTO login(LoginFormDTO loginFormDTO) {
        UserEntity userEntity= userRepo.findByEmailAndPwd(loginFormDTO.getEmail(), loginFormDTO.getPwd());
        if(userEntity !=null) {
            UserDTO userDTO = new UserDTO();
            BeanUtils.copyProperties(userEntity,userDTO);
            return userDTO;
        }
        return null;
    }

    @Override
    public boolean resetPwd(ResetPwdFormDTO resetPwdFormDTO) {

       String email = resetPwdFormDTO.getEmail();
       UserEntity entity = userRepo.findByEmail(email);

       //setting new pwd
       entity.setPwd(resetPwdFormDTO.getNewPwd());
       entity.setPwdUpdated("Yes");
       userRepo.save(entity); //UPSERT Method

        return false;
    }

   /* @Override
    public UserDTO getUserByEmail(String email) {
        return null;
    } */

    private String generateRandomPwd() {
        String upperCaseLetters = "ABCDEFGHIJKMNOPQRSTUVWXYZ";
        String lowerCaseLetters = "abcdefghijklmnopqrstuvwxyz";

        String alphabets = upperCaseLetters + lowerCaseLetters;

        Random random = new Random();
        StringBuffer generatedPwd = new StringBuffer();
        for (int i = 0; i<5;i++) {
            int randomIndex = random.nextInt(alphabets.length());
            generatedPwd.append(alphabets.charAt(randomIndex));
        }

    return generatedPwd.toString();
    }
}
