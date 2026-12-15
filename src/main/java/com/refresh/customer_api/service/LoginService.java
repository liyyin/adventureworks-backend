package com.refresh.customer_api.service;

import com.refresh.customer_api.dto.LoginRequest;
import com.refresh.customer_api.entity.PersonEmailAddress;
import com.refresh.customer_api.entity.PersonPassword;
import com.refresh.customer_api.exception.ResourceNotFoundException;
import com.refresh.customer_api.repository.PersonEmailAddressRepository;
import com.refresh.customer_api.repository.PersonPasswordRepository;
import com.refresh.customer_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class LoginService {

    private final PersonEmailAddressRepository personEmailAddressRepository;
    private final PersonPasswordRepository personPasswordRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final JwtService jwtService;

    public String login(LoginRequest loginRequest){

        PersonEmailAddress emailAddress = personEmailAddressRepository.findByEmailAddress(loginRequest.email())
                .orElseThrow(()->new ResourceNotFoundException("PersonEmailAddress",loginRequest.email()));

        PersonPassword personPassword = personPasswordRepository.findById(emailAddress.getBusinessEntityId())
                .orElseThrow(()-> new BadCredentialsException("Email Atau Password Salah"));

        if(bCryptPasswordEncoder.matches(loginRequest.password(),personPassword.getPasswordHash())){
            return jwtService.generateToken(loginRequest.email());
        }else {
            throw new BadCredentialsException("Email Atau Password salah");
        }
    }
}
