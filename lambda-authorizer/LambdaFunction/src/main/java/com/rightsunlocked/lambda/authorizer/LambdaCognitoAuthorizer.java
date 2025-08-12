// package com.rightsunlocked.lambda.authorizer;

// import com.amazonaws.services.lambda.runtime.Context;
// import com.amazonaws.services.lambda.runtime.RequestHandler;
// import com.auth0.jwk.JwkProvider;
// import com.auth0.jwk.JwkProviderBuilder;
// import com.auth0.jwt.JWT;
// import com.auth0.jwt.interfaces.DecodedJWT;
// import com.auth0.jwt.interfaces.RSAKeyProvider;
// import com.auth0.jwt.algorithms.Algorithm;
// import com.auth0.jwt.JWTVerifier;

// import java.security.interfaces.RSAPublicKey;
// import java.util.Base64;
// import java.util.HashMap;
// import java.util.Map;
// import java.util.concurrent.TimeUnit;

// public class LambdaCognitoAuthorizer implements RequestHandler<Map<String, Object>, Map<String, Object>> {

//     // Replace with your region and user pool ID
//     private static final String REGION = "us-east-1";
//     private static final String USER_POOL_ID = "us-east-1_mRMHbhU2y";
//     private static final String COGNITO_ISSUER = "https://cognito-idp." + REGION + ".amazonaws.com/" + USER_POOL_ID;
//     private static final String JWKS_URL = COGNITO_ISSUER;
//     private static final String EXPECTED_AUDIENCE = "3eqcmdh4n4n8knj2o9535pbm88";

//     private final JwkProvider jwkProvider;

//     public LambdaCognitoAuthorizer() {
//         this.jwkProvider = new JwkProviderBuilder(JWKS_URL)
//                 .cached(10, 24, TimeUnit.HOURS)
//                 .rateLimited(10, 1, TimeUnit.MINUTES)
//                 .build();
//     }

//     @Override
//     public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
//         try {
//             String token = getToken(event);

//             DecodedJWT decodedJWT = JWT.decode(token);

//             // Get the JWK based on the token's kid
//             RSAKeyProvider keyProvider = new RSAKeyProvider() {
//                 @Override
//                 public RSAPublicKey getPublicKeyById(String keyId) {
//                     try {
//                         System.out.println("keyId in key provider "+keyId);
//                         RSAPublicKey rsaPublicKey =  (RSAPublicKey) jwkProvider.get(keyId).getPublicKey();
//                         System.out.println("rsaPublicKey is: "+rsaPublicKey);
//                         return rsaPublicKey;
//                     } catch (Exception e) {
//                         System.out.println(e.getMessage());
//                         throw new RuntimeException("Unable to get public key from JWKS", e);
//                     }
//                 }

//                 @Override
//                 public String getPrivateKeyId() {
//                     return null;
//                 }


//                 @Override
//                 public java.security.interfaces.RSAPrivateKey getPrivateKey() {
//                     return null;
//                 }
//             };

//             Algorithm algorithm = Algorithm.RSA256(keyProvider);
//             JWTVerifier verifier = JWT.require(algorithm)
//                     .withIssuer(COGNITO_ISSUER)
//                     .withClaim("client_id",EXPECTED_AUDIENCE)
//                     .build();

//             verifier.verify(token);

//             String principalId = decodedJWT.getSubject();

           
//            String methodArn = (String) event.get("methodArn");
//             context.getLogger().log("Using methodArn: " + methodArn);
//             return generatePolicy(principalId, "Allow", methodArn);
           
//             //return generatePolicy(principalId, "Allow", "arn:aws:lambda:us-east-1:463308716855:function:rights-unlocked-YouthRightsFunction-CCY7NeRFucKx");

//         } catch (Exception e) {
//             context.getLogger().log("Authorization failed: " + e.getMessage());
//             return generatePolicy("user", "Deny", "arn:aws:lambda:us-east-1:463308716855:function:rights-unlocked-YouthRightsFunction-CCY7NeRFucKx");
//         }
//     }

//     private String getToken(Map<String, Object> event) {
//         Map<String, String> headers = (Map<String, String>) event.get("headers");
//         String authHeader = headers.getOrDefault("Authorization", headers.get("authorization"));
//         if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//             throw new RuntimeException("Missing or invalid Authorization header");
//         }
//         return authHeader.substring("Bearer ".length());
//     }

//     private Map<String, Object> generatePolicy(String principalId, String effect, String resource) {
//         Map<String, Object> authResponse = new HashMap<>();
//         authResponse.put("principalId", principalId);

//         if (effect != null && resource != null) {
//             Map<String, Object> policyDocument = new HashMap<>();
//             policyDocument.put("Version", "2012-10-17");

//             Map<String, String> statement = new HashMap<>();
//             statement.put("Action", "execute-api:Invoke");
//             statement.put("Effect", effect);
//             statement.put("Resource", resource);

//             policyDocument.put("Statement", new Map[]{statement});
//             authResponse.put("policyDocument", policyDocument);
//         }

//         return authResponse;
//     }
// }

package com.rightsunlocked.lambda.authorizer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.auth0.jwk.JwkProvider;
import com.auth0.jwk.JwkProviderBuilder;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.RSAKeyProvider;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.JWTVerifier;

import java.security.interfaces.RSAPublicKey;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class LambdaCognitoAuthorizer implements RequestHandler<Map<String, Object>, Map<String, Object>> {

    private static final String REGION = "us-east-1";
    private static final String USER_POOL_ID = "us-east-1_mRMHbhU2y";
    private static final String COGNITO_ISSUER = "https://cognito-idp." + REGION + ".amazonaws.com/" + USER_POOL_ID;
    private static final String JWKS_URL = COGNITO_ISSUER;
    private static final String EXPECTED_AUDIENCE = "3eqcmdh4n4n8knj2o9535pbm88";

    private final JwkProvider jwkProvider;

    public LambdaCognitoAuthorizer() {
        this.jwkProvider = new JwkProviderBuilder(JWKS_URL)
                .cached(10, 24, TimeUnit.HOURS)
                .rateLimited(10, 1, TimeUnit.MINUTES)
                .build();
    }

    @Override
    public Map<String, Object> handleRequest(Map<String, Object> event, Context context) {
        context.getLogger().log("Full event: " + event.toString());

        try {
            String token = getToken(event);
            context.getLogger().log("Extracted token: " + token);

            DecodedJWT decodedJWT = JWT.decode(token);
            context.getLogger().log("Decoded JWT subject: " + decodedJWT.getSubject());

            RSAKeyProvider keyProvider = new RSAKeyProvider() {
                @Override
                public RSAPublicKey getPublicKeyById(String keyId) {
                    try {
                        context.getLogger().log("keyId in key provider: " + keyId);
                        RSAPublicKey rsaPublicKey = (RSAPublicKey) jwkProvider.get(keyId).getPublicKey();
                        context.getLogger().log("rsaPublicKey is: " + rsaPublicKey);
                        return rsaPublicKey;
                    } catch (Exception e) {
                        context.getLogger().log("Error getting public key: " + e.getMessage());
                        throw new RuntimeException("Unable to get public key from JWKS", e);
                    }
                }

                @Override
                public String getPrivateKeyId() { return null; }

                @Override
                public java.security.interfaces.RSAPrivateKey getPrivateKey() { return null; }
            };

            Algorithm algorithm = Algorithm.RSA256(keyProvider);
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(COGNITO_ISSUER)
                    .withClaim("client_id", EXPECTED_AUDIENCE) // ✅ Access token fix
                    .build();

            verifier.verify(token);
            context.getLogger().log("Token verification succeeded.");

            String principalId = decodedJWT.getSubject();
            String methodArn = (String) event.get("methodArn");
            context.getLogger().log("Using methodArn: " + methodArn);

            return generatePolicy(principalId, "Allow", methodArn);

        } catch (Exception e) {
            context.getLogger().log("Authorization failed: " + e.getMessage());
            return generatePolicy("user", "Deny", "arn:aws:execute-api:us-east-1:463308716855:uhch1zsru1/*/*");
        }
    }

    private String getToken(Map<String, Object> event) {
        Map<String, String> headers = (Map<String, String>) event.get("headers");
        String authHeader = headers.getOrDefault("Authorization", headers.get("authorization"));
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        return authHeader.substring("Bearer ".length());
    }

    private Map<String, Object> generatePolicy(String principalId, String effect, String resource) {
        Map<String, Object> authResponse = new HashMap<>();
        authResponse.put("principalId", principalId);

        if (effect != null && resource != null) {
            Map<String, Object> policyDocument = new HashMap<>();
            policyDocument.put("Version", "2012-10-17");

            Map<String, String> statement = new HashMap<>();
            statement.put("Action", "execute-api:Invoke");
            statement.put("Effect", effect);
            statement.put("Resource", resource);

            policyDocument.put("Statement", new Map[]{statement});
            authResponse.put("policyDocument", policyDocument);
        }

        return authResponse;
    }
}