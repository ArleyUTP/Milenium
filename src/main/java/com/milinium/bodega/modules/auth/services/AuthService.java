package com.milinium.bodega.modules.auth.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.milinium.bodega.models.Usuario;
import com.milinium.bodega.modules.auth.services.dto.AuthRequest;
import com.milinium.bodega.modules.auth.services.dto.AuthResponse;
import com.milinium.bodega.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UsuarioRepository usuarioRepository;

    public AuthResponse authenticate(AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            UserDetails principal = (UserDetails) authentication.getPrincipal();

            Usuario usuario = usuarioRepository.findByUsername(principal.getUsername())
                    .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

            Instant now = Instant.now();
            Instant exp = now.plus(1, ChronoUnit.HOURS);

            String scope = principal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));

            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .subject(principal.getUsername())
                    .issuedAt(now)
                    .expiresAt(exp)
                    .claim("scope", scope)
                    .claim("userId", usuario.getIdUsuario())
                    .claim("rol", usuario.getRol())
                    .build();

            // Especificar el header JWS con el algoritmo HS256 para la firma simétrica
            JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();
            String token = jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();

            AuthResponse.UserInfo userInfo = AuthResponse.UserInfo.builder()
                    .idUsuario(usuario.getIdUsuario())
                    .nombre(usuario.getNombre())
                    .username(usuario.getUsername())
                    .rol(usuario.getRol())
                    .fechaCreacion(usuario.getFechaCreacion() != null ? usuario.getFechaCreacion().toString() : null)
                    .build();

            return AuthResponse.builder()
                    .token(token)
                    .expiresAt(exp)
                    .user(userInfo)
                    .build();
        } catch (BadCredentialsException ex) {
            throw ex;
        }
    }
}