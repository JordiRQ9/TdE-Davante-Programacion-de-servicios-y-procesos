package com.davante.smartdisponibility;

import java.util.concurrent.Semaphore;

/**
 *
 * @author Jordi
 */
public class SmartDisponibility {

    public static void main(String[] args) {
        Semaphore semaforo = new Semaphore(4);

        //Bucle para crear los 9 clientes/threads
        for (int i = 1; i <= 9; i++) {
            Cliente cliente = new Cliente("Cliente-" + i, semaforo);
            cliente.start(); //Inicia la ejecucion de un nuevo thread

        }
    }

    static class Cliente extends Thread {

        private final String cliente; //Variable que define al cliente.
        private final Semaphore semaforo; //Variable para el semafoto el cual sera compartido entre todos los threads

        //Array de 4 posiciones para los vehiculos  
        //false= vehiculo disponible
        //true= vehiculo ocupado
        private static final boolean[] vehiculos = new boolean[4];

        //El objeto "llave" se declara para utilizarlo como llave con la palabra clave "synchronized"
        //De esta forma si la llave se esta utilizando por un thread/cliente los demas no pueden acceder.
        private static final Object llave = new Object();

        //Constructor con los parametros del cliente y el semaforo
        public Cliente(String nombre, Semaphore semaforo) {
            this.cliente = nombre;
            this.semaforo = semaforo;
        }

        @Override
        public void run() {
            try {
                //El semaforo controla cuantos clientes acceden a las pruebas de vehiculos.
                semaforo.acquire(); //En caso de haber mas de 4, el resto esperan.
                //Variable para identificar el vehiculo en el Array.
                int numVehiculo = -1;
                //Se controla la ZONA CRITICA con el synchronized, para que solo 1 cliente pueda probar el vehiculo a la vez
                //Sin esta restriccion se podría asignar un mismo vehiculo a diferentes clientes a la vez.
                synchronized (llave) {
                    for (int i = 0; i < vehiculos.length; i++) {
                        if (!vehiculos[i]) {
                            vehiculos[i] = true;
                            numVehiculo = i + 1;
                            break;
                        }
                    }
                }

                System.out.println(cliente + " esta probando el vehiculo : " + numVehiculo);
                //Se multiplican por 1000 para convertirlo en milisegundos
                //Thread Sleep necesita el tiempo en milisegundos.
                int tiempoMinimo = 2 * 1000;
                int tiempoMaximo = 5 * 1000;
                int tiempoPrueba = (tiempoMinimo) + (int) (Math.random() * ((tiempoMaximo - tiempoMinimo) + 1));
                System.out.println("La prueba del cliente " + cliente + " durara: " + tiempoPrueba / 1000 + " segundos");
                //Se pausa el hilo segun el tiempo aleatorio establecido anteriormente.
                //Esto simula la utilización del vehiculo.
                Thread.sleep(tiempoPrueba);
                System.out.println(cliente + " ha terminado de probar el vehiculo : " + numVehiculo);

                //Este synchronized se encarga de liberar los vehiculos ya probados para que otros clientes/threads
                //puedan utilizarlo.
                //Tambien es una ZONA CRITICA ya que solo se debe cambiar por un cliente a la vez.
                synchronized (llave) {
                    vehiculos[numVehiculo - 1] = false;
                }

            } catch (InterruptedException e) {
                System.out.println(cliente + " fue interrumpido");
            } finally {//Se añade el finally para evitar que por un error no se cierre el semaforo.
                //Se libera el semaforo
                System.out.println("Vehiculo liberado");
                semaforo.release();
            }
        }
    }

}
