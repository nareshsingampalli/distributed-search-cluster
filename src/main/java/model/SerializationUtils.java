package model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class SerializationUtils {

    // Convert object -> byte[]
    public static byte[] serialize(Object object) {
    	  ByteArrayOutputStream bos = new ByteArrayOutputStream();
          ObjectOutputStream out =null;
    	
    	try {
          out = new ObjectOutputStream(bos);

            out.writeObject(object);
            out.flush();
            return bos.toByteArray();
        } catch (IOException e) {
        }
        return new byte[] {};
    }

    // Convert byte[] -> object
    @SuppressWarnings("unchecked")
    public static Object deserialize(byte[] data) {
    	 ByteArrayInputStream bis = new ByteArrayInputStream(data);
         ObjectInputStream in =null;
    	try {
         in  = new ObjectInputStream(bis);
      
            return  in.readObject();

        } catch (IOException | ClassNotFoundException e) {
        }
    	return null;
    }
}