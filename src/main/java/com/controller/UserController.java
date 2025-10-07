package com.controller;

import com.entity.DTO.RegisterFormDTO;
import com.entity.DTO.LoginFormDTO;
import com.entity.DTO.UserDTO;
import com.entity.DTO.QuoteApiResponseDTO;
import com.entity.DTO.ResetPwdFormDTO;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.services.DashboardService;
import com.services.UserService;

import java.util.Map;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private DashboardService dashboardService;


    @GetMapping("/register")
    public String loadRegisterPage(Model model) {
        Map<Integer,String> countriesMap = userService.getCountries();
        model.addAttribute("countries",countriesMap);

        RegisterFormDTO registerFormDTO = new RegisterFormDTO();
        model.addAttribute("registerForm", registerFormDTO);

        return "register";

    }

    @GetMapping("/states/{countryId}")
    @ResponseBody
    public String getStates(@PathVariable Integer countryId, Model model) {
        Map<Integer,String>  statesMap = userService.getStates(countryId);
        model.addAttribute("states",statesMap);
        return "statesMap";

    }

    @GetMapping("/states/{stateId}")
    @ResponseBody
    public String getCities(@PathVariable Integer stateId, Model model) {
        Map<Integer,String>  citiesMap = userService.getStates(stateId);
        model.addAttribute("cities",citiesMap);
        return "citiesMap";

    }

    @PostMapping("/register")
    public String handleRegistration(RegisterFormDTO registerFormDTO, Model model) {

        boolean status = userService.duplicateEmailCheck(registerFormDTO.getEmail());
        if(status) {
            // user has already registered with same email
            model.addAttribute("emsg","Duplicate Email Found");
        } else {
            boolean saveUser = userService.saveUser(registerFormDTO);
            if(saveUser) {
                //user saved
                model.addAttribute("smsg","Registration Successful,Please check your email...!!");
            } else {
                //failed to save
                model.addAttribute("emsg","Duplicate Email Found");
            }

        }
        model.addAttribute("countries",userService.getCountries());
        return "register";

    }

    @GetMapping("/")
    public String index(Model model) {
        LoginFormDTO loginFormDTO = new LoginFormDTO();
        model.addAttribute("loginForm",loginFormDTO);

        return "login";
    }

    @PostMapping("/login")
    public String handleUserLogin(LoginFormDTO loginFormDTO,Model model) {

        UserDTO userDTO = userService.login(loginFormDTO);

        if(userDTO == null) {
            model.addAttribute("emsg","Invalid Credentials");
        } else {
            String pwdUpdated = userDTO.getPwdUpdated();
            if("Yes".equals(pwdUpdated)) {
                //display dashboard
                return "redirect:dashboard";
            } else {
                //display reset pwd page
                return "redirect:reset-pwd-page?email="+userDTO.getEmail();
            }
        }
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        QuoteApiResponseDTO quoteApiResponseDTO = dashboardService.getQuote();
        model.addAttribute("quote",quoteApiResponseDTO);
        return "dashboard";
    }

    @GetMapping("/reset-pwd-page")
    public String loadResetPwdPage(@RequestParam String email, Model model) {
        ResetPwdFormDTO resetPwdFormDTO = new ResetPwdFormDTO();
        resetPwdFormDTO.setEmail(email);

        return "resetPwd";

    }

    @PostMapping("/resetPwd")
    public String handlePwdReset(ResetPwdFormDTO resetPwdFormDTO, Model model) {
        boolean resetPwd = userService.resetPwd(resetPwdFormDTO);
        if(resetPwd) {
            return "redirect:dashboard";
        }
        return "resetPwd";
    }


}
