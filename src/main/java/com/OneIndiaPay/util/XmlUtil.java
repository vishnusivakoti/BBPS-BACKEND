package com.OneIndiaPay.util;


import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import java.io.StringReader;
import java.io.StringWriter;

public class XmlUtil {
    
    /**
     * Convert Java object to XML string
     */
    public static <T> String toXml(T object) {
        try {
            JAXBContext context = JAXBContext.newInstance(object.getClass());
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
            
            StringWriter writer = new StringWriter();
            marshaller.marshal(object, writer);
            return writer.toString();
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to XML", e);
        }
    }
    
    /**
     * Convert XML string to Java object
     */
    public static <T> T fromXml(String xml, Class<T> clazz) {
        try {
            JAXBContext context = JAXBContext.newInstance(clazz);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            StringReader reader = new StringReader(xml);
            return (T) unmarshaller.unmarshal(reader);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert XML to object", e);
        }
    }
}
