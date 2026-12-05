/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bitacora;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edgar
 */
public class BitacoraDAO implements BitacoraI{
    private static List<Bitacora> bitacoras;
    

    public BitacoraDAO() {
    }

    // esto es para que no se cree otra lista de bitacora, Sigleton
    public static synchronized List<Bitacora> getIntancia(){
        if(bitacoras==null){
            bitacoras=new ArrayList<Bitacora>();
        }
        return bitacoras;
    }
    
    @Override
    public List<Bitacora> listaBitacoras() {
        return this.listaBitacoras();
    }

    @Override
    public void crear(String evento, String usuario) {
        if(evento!= null&&usuario!= null){
            Bitacora bit= new Bitacora();
            bit.setUsuario(usuario);
            bit.setEvento(evento);
            bit.setFecha(LocalDateTime.now());
            bitacoras.add(bit);
            System.out.println("Se creo un Evento");
        }else{
            System.out.println("Fallo en crear un Evento");
        }
    }

    @Override
    public void imprimirLista() {
        for (int i = 0; i < bitacoras.size(); i++) {
            System.out.println("• "+ bitacoras.get(i).toString());
        }
    }
    
}
