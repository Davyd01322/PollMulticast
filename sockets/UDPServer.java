package sockets;

import java.net.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.time.*;

public class UDPServer {
	public static void main(String args[]) {
		String remoteHost = "239.0.0.1";
		int serverPort = 4446;

		String tipo = "";
		String origem = "";
		String dado = "";

		try {
			Map<MeiosDeTransporte,Integer> candidatos = new HashMap<>();

			candidatos.put(new Moto("Honda", "cgFan160", "Vermelha", "BL4CK"),0);
			candidatos.put(new Moto("Honda", "NRX160", "Preta", "D4RT2"),0);
			candidatos.put(new Moto("Yamaha", "xj6", "Azul", "M4D4R4"),0);
			candidatos.put(new CarroDePasseio("Subaru", "ImprezaWRX", "Azul", "L1GTH"),0);
			candidatos.put(new CarroDePasseio("Wolkswagen", "Golf", "Branco", "J0H4N"),0);
			candidatos.put(new CarroDePasseio("Honda", "Civic", "Prata", "M4R1K"),0);
			candidatos.put(new CarroDePasseio("Chevrolet", "Camaro", "Amarelo", "ER3N"),0);
			candidatos.put(new Onibus("Wolskwagem", "Scolarship", "Amarelo", "5CH00L"),0);
			candidatos.put(new Caminhao("Mercedes", "Axor", "Prata", "154BEL4"),0);
			candidatos.put(new Caminhao("Ford", "Torqshift", "Prata", "D4K1"),0);
			
			NetworkInterface netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
			MulticastSocket socket = new MulticastSocket(serverPort);
        	InetAddress group = InetAddress.getByName(remoteHost);
			InetSocketAddress addr = new InetSocketAddress(group, serverPort);
			System.out.println("Servidor iniciado");
			
			String mensagem = "";
			DatagramPacket send_packet;
			
			byte[] buffer = new byte[1024];
			DatagramPacket received_packet = new DatagramPacket(buffer, buffer.length);
			String recebido = "";
			socket.setReceiveBufferSize(65536);
			Instant inicio = Instant.now();

			while(true){
				mensagem =  "SERVER|INFO|Vote no veiculo que mais te agradou: ";
				send_packet = new DatagramPacket(mensagem.getBytes(), mensagem.length(), group, serverPort);
				socket.send(send_packet);

				int i = 1;
				for(MeiosDeTransporte m : candidatos.keySet()){
					mensagem = "SERVER|INFO|" + String.valueOf(i) + ": " + m.toString();
					send_packet = new DatagramPacket(mensagem.getBytes(), mensagem.length(), group, serverPort);
					socket.send(send_packet);
					i += 1;
				}
				mensagem = "SERVER|END|end";
				send_packet = new DatagramPacket(mensagem.getBytes(), mensagem.length(), group, serverPort);
				socket.send(send_packet);

				socket.joinGroup(addr, netIf);

				socket.receive(received_packet);
				recebido = new String(received_packet.getData(),0,received_packet.getLength());
				String[] partes = recebido.split("\\|");
				origem = partes[0];
				tipo = partes[1];
				dado = partes[2];
				
				Instant t1 = Instant.now();
				try{
					while(!origem.equals("CLIENT") && Duration.between(t1, Instant.now()).getSeconds() < 5){
						socket.receive(received_packet);
						recebido = new String(received_packet.getData(),0,received_packet.getLength());
						partes = recebido.split("\\|");
						origem = partes[0];
						tipo = partes[1];
						dado = partes[2];
					}
				} catch(IndexOutOfBoundsException e){
					System.out.println(origem);
				}

				if(origem.equals("CLIENT")){
					switch (tipo) {
						case "VOTE":
							i = Integer.parseInt(dado);
							break;
						default:
							System.out.println(partes[2]);
							break;
					}
				} else{
					if(origem.equals("SERVER")){
						//System.out.println(partes[1]);
					}
				}
				
				int count = 1;
				for(MeiosDeTransporte m : candidatos.keySet()){
					if(count == i){
						candidatos.replace(m, candidatos.get(m) + 1);
					}
					count += 1;
				}

				if(Duration.between(inicio, Instant.now()).getSeconds() >= 12){
					for(MeiosDeTransporte m : candidatos.keySet()){
						System.out.println(m.modelo + ": " + candidatos.get(m) + " votos");
						mensagem = "SERVER|RESULT|" + m.modelo + ": " + candidatos.get(m) + " votos";
						send_packet = new DatagramPacket(mensagem.getBytes(), mensagem.length(), group, serverPort);
						socket.send(send_packet);
					}
					socket.close();
					break;
				}
				socket.leaveGroup(addr, netIf);		
			}
		} catch(UnknownHostException e){
			System.out.println("[1] UnknowHostException: " + e);
		} catch(IOException e){
			System.out.println("[2] IOException: " + e.getMessage());
		} catch(IllegalArgumentException e){
			System.out.println("[3] IllegalArgumentException: " + e.getMessage());
		}
	}
	public static boolean isOnlyAlfa(String s){
		boolean flag = false;
		try{
			int i = Integer.parseInt(s);
		}catch(NumberFormatException e){
			flag = true;
		}
		return flag;
	}
}