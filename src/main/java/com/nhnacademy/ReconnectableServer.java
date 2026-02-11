/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + ... (Copyright text omitted) ...
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Echo Server (Reconnectable)
 * 한 클라이언트의 연결이 끊어지면 다음 클라이언트를 기다립니다.
 */
public class ReconnectableServer {
    public static void echoHandler(Socket socket) {
        // TODO#1-1: 인수의 유효성을 검사합니다. 유효하지 않을 경우, IllegalArgumentException()을 발생시킵니다.
        if (socket == null) {
            throw new IllegalArgumentException("소캣은 null이면 안됩니다.");
        }

        /*
         * TODO#1-2: 소켓에서 데이터 송수신을 위한 I/O Stream을 가져와 관련 객체를 생성하고,
         * 클라이언트와 데이터를 주고 받습니다.
         */
        try (Scanner socketIn = new Scanner(socket.getInputStream());
             PrintStream socketOut = new PrintStream(socket.getOutputStream())) {

            while (!Thread.currentThread().isInterrupted()) {
                // 클라이언트 연결 종료 확인
                if (!socketIn.hasNextLine()) {
                    break;
                }

                String line = socketIn.nextLine();
                if (line.isEmpty()) {
                    break;
                }

                System.out.println("수신: " + line);
                socketOut.println(line); // 에코 전송
            }

        } catch (NoSuchElementException e) {
            System.err.println("클라이언트 연결이 비정상적으로 종료되었습니다.");
        } catch (IOException e) {
            System.err.println("데이터 통신 중 오류 발생: " + e.getMessage());
        }
        // try-with-resources에 의해 스트림이 닫히면서 소켓도 함께 닫힙니다.
        System.out.println("클라이언트와의 연결을 종료합니다.");
    }

    public static void main(String[] args) {
        int port = 12345;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("재접속 가능한 에코 서버가 시작되었습니다. (Port: " + port + ")");

            // 서버가 죽지 않고 계속 돌기 위한 루프
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("클라이언트 연결을 기다립니다...");

                /*
                 * TODO#1-3: 클라이언트 접속을 기다리며, 접속하여 생성되는 소켓으로 메시지를 주고 받습니다.
                 * 연결이 끊어지면, 다시 접속을 기다립니다.
                 */
                try (Socket socket = serverSocket.accept()) {
                    System.out.printf("클라이언트가 연결되었습니다. (%s:%d)%n",
                            socket.getInetAddress().getHostAddress(), socket.getPort());

                    // 핸들러 호출 (여기서 클라이언트와 대화가 끝날 때까지 블로킹됩니다)
                    echoHandler(socket);

                } catch (IOException e) {
                    System.err.println("클라이언트 수락 중 오류 발생: " + e.getMessage());
                }

                // 하나의 클라이언트와 통신이 끝나면, 루프의 처음으로 돌아가 다시 accept()를 수행합니다.
            }
        } catch (IOException e) {
            System.err.println("서버 소켓 오류: " + e.getMessage());
        }
    }
}