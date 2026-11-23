package com.example.demo.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration(proxyBeanMethods = false)
public class JwtConfig {
    public static final String ISSUER = "todo-api";

    @Bean
    KeyPair jwtKeyPair(
            @Value("${app.jwt.private-key}") Resource privateKeyFile,
            @Value("${app.jwt.public-key}") Resource publicKeyFile
    ) throws Exception {
        KeyFactory rsa = KeyFactory.getInstance("RSA");

        var privateKey = (RSAPrivateKey) rsa.generatePrivate(
                new PKCS8EncodedKeySpec(
                        readPem(privateKeyFile, "PRIVATE KEY")
                )
        );

        var publicKey = (RSAPublicKey) rsa.generatePublic(
                new X509EncodedKeySpec(
                        readPem(publicKeyFile, "PUBLIC KEY")
                )
        );

        return new KeyPair(publicKey, privateKey);
    }

    private static byte[] readPem(
            Resource resource, String type
    ) throws IOException {
        String pem;

        try (var stream = resource.getInputStream()) {
            pem = new String(
                    stream.readAllBytes(),
                    StandardCharsets.US_ASCII
            );
        }

        String base64 = pem
                .replace("-----BEGIN " + type + "-----", "")
                .replace("-----END " + type + "-----", "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(base64);
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair jwtKeyPair) {
        RSAKey jwk = new RSAKey.Builder(
                (RSAPublicKey) jwtKeyPair.getPublic()
        )
                .privateKey(
                        (RSAPrivateKey) jwtKeyPair.getPrivate()
                )
                .keyID("practice7")
                .build();

        return new NimbusJwtEncoder(
                new ImmutableJWKSet<>(new JWKSet(jwk))
        );
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair jwtKeyPair) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(
                        (RSAPublicKey) jwtKeyPair.getPublic()
                )
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(ISSUER)
        );

        return decoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        var authorities = new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("roles");
        authorities.setAuthorityPrefix("");

        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);

        return converter;
    }
}
