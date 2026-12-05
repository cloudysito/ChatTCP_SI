/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bitacora;


import java.util.List;

/**
 *
 * @author edgar
 */
public interface BitacoraI {
    public List<Bitacora> listaBitacoras();
    public void crear(String evento, String usuario);
    public void imprimirLista();
}
