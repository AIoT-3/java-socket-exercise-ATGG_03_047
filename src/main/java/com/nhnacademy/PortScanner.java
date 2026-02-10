/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + ... (Copyright text omitted) ...
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy;

import java.io.IOException;
import java.net.Socket;
import java.util.LinkedList;
import java.util.List;

/**
 * Main 클래스는 포트 스캐너를 구현하는 클래스입니다.
 */
public class PortScanner {
    static final int MIN_PORT = 1;
    static final int MAX_PORT = 65535;

    String host;
    int startPort = MIN_PORT;
    int endPort = MAX_PORT;
    List<Integer> portList = new LinkedList<>();

    /**
     * PortScanner 클래스의 생성자입니다.
     *
     * @param host      호스트
     * @param startPort 포트 스캐닝을 시작할 포트
     * @param endPort   포트 스캐닝을 끝낼 포트
     */
    public PortScanner(String host, int startPort, int endPort) {
        // TODO#1-1: 시작과 끝을 반대로 입력한 경우, 변경해 줍니다.
        if (startPort > endPort) {
            int temp = startPort;
            startPort = endPort;
            endPort = temp;
        }

        // TODO#1-2: 인수를 검증합니다. host는 null이 아니어야 하고, 포트는 1 ~ 65535내에서만 가능합니다.
        // 인수 검증을 실패한 경우, IllegalArgumentException을 발생 시킵니다.
        if (host == null || startPort < MIN_PORT || endPort > MAX_PORT || startPort > MAX_PORT || endPort < MIN_PORT) {
            throw new IllegalArgumentException("Host cannot be null and ports must be between " + MIN_PORT + " and " + MAX_PORT);
        }

        this.host = host;
        this.startPort = startPort;
        this.endPort = endPort;
    }

    /**
     * 현재 포트 목록을 반환합니다.
     *
     * @return 포트 목록
     */
    public List<Integer> getPortList() {
        return portList;
    }

    /**
     * 설정된 호스트와 포트 범위에 대해 포트 스캐닝을 수행합니다.
     */
    public void scan() {
        System.out.printf("Scanning %s from port %d to %d...%n", host, startPort, endPort);

        // TODO#1-3: 이전에 스캔하여 찾은 목록을 삭제합니다.
        portList.clear();

        for (int port = startPort; port <= endPort; port++) {
            // TODO#1-4: 소켓을 생성해 정상적으로 연결되는 경우, 포트를 저장합니다.
            // try-with-resources 구문을 사용하여 연결 성공 시 소켓을 즉시 닫아주어야 합니다.
            try (Socket socket = new Socket(host, port)) {
                // 예외가 발생하지 않고 여기까지 왔다면 연결 성공(포트 열림)
                portList.add(port);
                System.out.println("Found open port: " + port); // 진행 상황 확인용 출력
            } catch (IOException ignore) {
                // 연결 실패(포트 닫힘 또는 타임아웃) - 무시하고 계속 진행
            }
        }
        System.out.println("Scan complete.");
    }

    /**
     * Main 메소드는 포트 스캐너를 실행하는 메소드입니다.
     *
     * @param args 명령행 인수
     */
    public static void main(String[] args) {
        String host = "localhost";

        // TODO#2-1: 찾고자 하는 포트 범위의 시작을 지정하세요.
        // 전체 스캔은 시간이 오래 걸리므로, 테스트를 위해 범위를 좁히거나
        // 앞서 실습한 포트(12345) 근처를 스캔해보는 것이 좋습니다.
        int startPort = 1;

        // TODO#2-2: 찾고자 하는 포트 범위의 마지막을 지정하세요.
        int endPort = 12350;

        try {
            PortScanner portScanner = new PortScanner(host, startPort, endPort);
            portScanner.scan();

            if (!portScanner.getPortList().isEmpty()) {
                System.out.println("=== 열려 있는 포트 목록 ===");
                for (Integer port : portScanner.getPortList()) {
                    System.out.printf("포트[%d]가 열려 있습니다.%n", port);
                }
            } else {
                System.out.printf("요청하신 범위[%d ~ %d]내에 열려 있는 포트가 없습니다.%n", startPort, endPort);
            }
        } catch (IllegalArgumentException e) {
            System.err.println("설정 오류: " + e.getMessage());
        }
    }
}