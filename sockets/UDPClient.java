package sockets;

import java.net.*;
import java.io.*;

import java.util.Scanner;

public class UDPClient {
	public static void main(String args[]) {
		try{
			int serverPort = 4446;
			String remoteHost = "239.0.0.1";

			NetworkInterface netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());
			MulticastSocket socket = new MulticastSocket(serverPort);
        	InetAddress group = InetAddress.getByName(remoteHost);
			InetSocketAddress addr = new InetSocketAddress(group, serverPort);

			Scanner reader = new Scanner(System.in);
			Boolean flag = true;
			byte[] buffer = new byte[1024];
			DatagramPacket received_packet = new DatagramPacket(buffer, buffer.length);
			String recebido = "";

			String mensagem = "";
			DatagramPacket send_packet;

			socket.joinGroup(addr, netIf);
			while(true){
				socket.receive(received_packet);
				recebido = new String(received_packet.getData(),0,received_packet.getLength());
				String[] partes = recebido.split("\\|");
				
				String origem = partes[0];
				String tipo = partes[1];
				String dado = partes[2];
				
				if(origem.equals("SERVER")){
					switch (tipo) {
						case "INFO":
							System.out.println(dado);
							break;
						case "END":
							mensagem = "CLIENT|VOTE|";
							mensagem += reader.nextLine();
							send_packet = new DatagramPacket(mensagem.getBytes(),mensagem.length(),group,serverPort);
							socket.send(send_packet);
							break;
						case "RESULT":
							System.out.println(dado);
							break;
						default:
							break;
					}
				} else{
					System.out.println("Recebi uma mensagem de outro remetente: " + origem + ". Conteúdo da mensagem: " + dado);
				}
			}
		} catch (UnknownHostException e) {
			System.out.println("[1] UnknowHostException:" + e.getMessage());
		} catch(IOException e){
			System.out.println("[2] IOException: " + e.getMessage());
		}
	}
}