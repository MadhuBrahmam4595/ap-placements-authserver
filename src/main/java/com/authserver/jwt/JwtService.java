package com.authserver.jwt;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.authserver.model.TokenRequestModel;
import com.authserver.model.ValidateTokenRequestModel;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	private final static Logger logger = LoggerFactory.getLogger(JwtService.class);
	
	public boolean isTokenValid(ValidateTokenRequestModel validateTokenRequestModel) {
		logger.info("isTokenValid"+validateTokenRequestModel.toString());
		boolean validToken = false;
		
			boolean expired = isTokenExpired(validateTokenRequestModel);
			if(expired) { validToken = false; }
			else { validToken = true; }
		
		return  validToken;
	}
	
	
	private boolean isTokenExpired(ValidateTokenRequestModel validateTokenRequestModel) {
		logger.info("isTokenExpired"+validateTokenRequestModel.toString());
		// TODO Auto-generated method stub
		return extractExpiration(validateTokenRequestModel).before(new Date());
	}

	private Date extractExpiration(ValidateTokenRequestModel validateTokenRequestModel) {
		// TODO Auto-generated method stub
		logger.info("extractExpiration"+validateTokenRequestModel.toString());
		return extractClaim(validateTokenRequestModel, Claims::getExpiration);
	}
	
	public <T> T extractClaim(ValidateTokenRequestModel validateTokenRequestModel, Function<Claims, T> claimsResolver) {
		logger.info("extractClaim"+validateTokenRequestModel.toString());
		final Claims claims = extractAllClaims(validateTokenRequestModel);
		logger.info("claims"+claims.toString());
		return claimsResolver.apply(claims);
	}
	private Claims extractAllClaims(ValidateTokenRequestModel validateTokenRequestModel) {
		logger.info("extractAllClaims=>"+validateTokenRequestModel.getJwtToken());
		logger.info("extractAllClaims=>"+validateTokenRequestModel.getSecretKey());
		return Jwts
				.parserBuilder()
				.setSigningKey(getSignInKey(validateTokenRequestModel.getSecretKey()))
				.build()
				.parseClaimsJws(validateTokenRequestModel.getJwtToken())
				.getBody();
	}
	public String generateToken(TokenRequestModel tokenRequestModel) {
		return Jwts
				.builder()
				.setClaims(tokenRequestModel.getData())
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
				.signWith(getSignInKey(tokenRequestModel.getSecretKey()), SignatureAlgorithm.HS256)
				.compact();
	}
	
	private Key getSignInKey(String secretKey) {
		// TODO Auto-generated method stub
		byte[] keyBytes = Decoders.BASE64.decode(secretKey);
		return Keys.hmacShaKeyFor(keyBytes);
	}
}
