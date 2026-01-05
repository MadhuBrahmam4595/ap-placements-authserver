package com.authserver.controller;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.authserver.exception.ErrorResponse;
import com.authserver.jwt.JwtService;
import com.authserver.model.TokenRequestModel;
import com.authserver.model.TokenResponseModel;
import com.authserver.model.ValidateTokenRequestModel;

@RestController
public class HomeController {
	
	private final static Logger logger = LoggerFactory.getLogger(HomeController.class);

	@Autowired
	private JwtService jwtService;

	@GetMapping("/hello")
	public String hello() {
		return "Hello from controller";
	}

	@PostMapping("/generateToken")
	public ResponseEntity<?> generateToken(@RequestBody TokenRequestModel tokenRequestModel) {
		TokenResponseModel tokenResponseModel = new TokenResponseModel();
		try {
			if(tokenRequestModel.getSecretKey().length() <= 42) {
				ErrorResponse errorResponse = new ErrorResponse(new Date(), "Secret Key length should more than 42 characters");
				return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
			}
			String token = jwtService.generateToken(tokenRequestModel);
			tokenResponseModel.setJwtToken(token);
			tokenResponseModel.setData(tokenRequestModel.getData());

		} catch (Exception e) {
			e.printStackTrace();
			ErrorResponse errorResponse = new ErrorResponse(new Date(), "INVALID REQUEST");
			return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
		}

		return ResponseEntity.ok(tokenResponseModel);

	}

	@PostMapping("/validateToken")
	public ResponseEntity<?> validateToken(@RequestBody ValidateTokenRequestModel validateTokenRequestModel) {
		logger.info("validateTokenRequestModel=>"+validateTokenRequestModel.toString());
		try {
			boolean validToken = jwtService.isTokenValid(validateTokenRequestModel);
			logger.info(String.valueOf(validToken));
			if (validToken) {
				return ResponseEntity.ok(validToken);
			} else {
				ErrorResponse errorResponse = new ErrorResponse(new Date(), "INVALID REQUEST");
				return new ResponseEntity<ErrorResponse>(errorResponse, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			System.out.println("exception is arised");
			ErrorResponse errorResponse = new ErrorResponse(new Date(), "INVALID TOKEN");
			return new ResponseEntity<ErrorResponse>(errorResponse, HttpStatus.BAD_REQUEST);
		}

	}

}
