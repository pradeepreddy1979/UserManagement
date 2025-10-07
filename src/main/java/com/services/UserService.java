package com.services;

import com.entity.DTO.LoginFormDTO;
import com.entity.DTO.RegisterFormDTO;
import com.entity.DTO.ResetPwdFormDTO;
import com.entity.DTO.UserDTO;

import java.util.Map;

public interface UserService {

    public Map<Integer, String > getCountries();

    public Map<Integer, String> getStates(Integer countryId);

    public Map<Integer, String> getCities(Integer stateId);

    public boolean duplicateEmailCheck(String email);

    public boolean saveUser(RegisterFormDTO regFormDTO);

    public UserDTO login(LoginFormDTO loginFormDTO);

    public boolean resetPwd(ResetPwdFormDTO resetPwdFormDTO);

   // public UserDTO getUserByEmail(String email);


}
