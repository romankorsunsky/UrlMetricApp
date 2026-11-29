package kors.roma.dev.controller;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import kors.roma.dev.clients.AuthClient;
import kors.roma.dev.clients.RegistrationClient;
import kors.roma.dev.dto.request.AuthRequestDTO;
import kors.roma.dev.dto.request.RegistrationRequestDTO;
import kors.roma.dev.dto.response.AuthenticationResponseDTO;
import kors.roma.dev.dto.response.CreatedUserData;
import kors.roma.dev.dto.response.RegistrationResponseDTO;

@RestController
@RequestMapping("api/v1/users")
public class AuthEndpointsController{
    private final RegistrationClient regClient;
    private final AuthClient authClient;

    @Autowired
    public AuthEndpointsController(RegistrationClient regClient,
        AuthClient authClient){
        this.regClient = regClient;
        this.authClient = authClient;
    }
    
    @RequestMapping(path="auth",method=RequestMethod.POST)
    public ResponseEntity<AuthenticationResponseDTO> authenticate(@RequestBody AuthRequestDTO req){
        try{
            var resp = authClient.authenticateUser(req);
            var respDTO = new AuthenticationResponseDTO(
                resp.getAuthenticationSucceeded(),
                resp.getToken());
            return ResponseEntity.ok(respDTO);
        }
        catch (RuntimeException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(null);
        }

    }

    @RequestMapping(path="register",method=RequestMethod.POST)
    public ResponseEntity<RegistrationResponseDTO> registerUser(@RequestBody RegistrationRequestDTO regReq){
        RegistrationResponseDTO respDTO;
        try {
            var resp = regClient.tryCallRegisterUser(regReq);
            CreatedUserData data;
            boolean created;
            HttpStatus status;
            if (resp.getSuccess() == false){
                data = null;
                created = false;
                status = HttpStatus.INTERNAL_SERVER_ERROR;
            }
            else{
                data = new CreatedUserData(
                    resp.getUserid(),
                    Instant.ofEpochSecond(resp.getCretedAt()));
                created = true;
                status = HttpStatus.CREATED;
            }
            respDTO = new RegistrationResponseDTO(created,data);

            return new ResponseEntity<>(respDTO, status);

        } catch (Exception e) {
            e.printStackTrace();
            respDTO = new RegistrationResponseDTO(false, null);
            return new ResponseEntity<>(respDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}