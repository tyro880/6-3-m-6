package com.customs.infrastructure.customs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.crypto.*;
import javax.xml.crypto.dsig.XMLSignature;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMValidateContext;
import javax.xml.crypto.dsig.keyinfo.KeyInfo;
import javax.xml.crypto.dsig.keyinfo.KeyValue;
import javax.xml.crypto.dsig.keyinfo.X509Data;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.util.Iterator;

@Slf4j
@Service
public class CallbackSignatureVerifier {

    @Value("${customs.callback.verify-signature:false}")
    private boolean verifySignatureEnabled;

    @Value("${customs.callback.trusted-cert-path:}")
    private String trustedCertPath;

    public boolean verify(String xmlContent) {
        if (!verifySignatureEnabled) {
            return true;
        }

        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            Document doc = dbf.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));

            NodeList signatureNodes = doc.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature");
            if (signatureNodes.getLength() == 0) {
                log.warn("No XML signature found in customs callback");
                return false;
            }

            XMLSignatureFactory fac = XMLSignatureFactory.getInstance("DOM");
            DOMValidateContext valContext = new DOMValidateContext(
                    new CustomsKeySelector(), signatureNodes.item(0));

            XMLSignature signature = fac.unmarshalXMLSignature(valContext);
            boolean valid = signature.validate(valContext);

            if (!valid) {
                log.warn("Customs callback XML signature validation failed");
            }
            return valid;
        } catch (Exception e) {
            log.error("Error verifying customs callback signature", e);
            return false;
        }
    }

    private class CustomsKeySelector extends KeySelector {
        @Override
        public KeySelectorResult select(KeyInfo keyInfo, Purpose purpose,
                                         AlgorithmMethod method, XMLCryptoContext context)
                throws KeySelectorException {
            Iterator<?> iter = keyInfo.getContent().iterator();
            while (iter.hasNext()) {
                Object info = iter.next();
                if (info instanceof X509Data x509Data) {
                    for (Object cert : x509Data.getContent()) {
                        if (cert instanceof X509Certificate x509Cert) {
                            PublicKey publicKey = x509Cert.getPublicKey();
                            return () -> publicKey;
                        }
                    }
                }
                if (info instanceof KeyValue keyValue) {
                    try {
                        PublicKey publicKey = keyValue.getPublicKey();
                        return () -> publicKey;
                    } catch (Exception e) {
                        throw new KeySelectorException(e);
                    }
                }
            }
            throw new KeySelectorException("No suitable key found in KeyInfo");
        }
    }
}
