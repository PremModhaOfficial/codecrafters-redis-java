import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;

import util.Parser;
import util.exeptions.parseError;
import util.*;

public class Main {
  final static int port = 6379;

  public static void main(String[] args) {
    System.out.println("Logs from your program will appear here!");
    try {
      ServerSocketChannel serverSocketChannel = ServerSocketChannel.open();
      Selector selector = Selector.open();

      serverSocketChannel.configureBlocking(false);
      serverSocketChannel.bind(new InetSocketAddress(port));
      serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

      System.out.println("Server listening on port 6379 with non-blocking I/O...");

      while (true) {
        selector.select();

        Set<SelectionKey> selectionKey = selector.selectedKeys();
        Iterator<SelectionKey> kIterator = selectionKey.iterator();

        while (kIterator.hasNext()) {
          SelectionKey key = kIterator.next();

          if (key.isAcceptable()) {
            SocketChannel clientChannel = serverSocketChannel.accept();
            clientChannel.configureBlocking(false);
            clientChannel.register(selector, SelectionKey.OP_READ);
            System.out.println("New client connected: " + clientChannel.getRemoteAddress());

          } else if (key.isReadable()) {
            SocketChannel clientChannel = (SocketChannel) key.channel();
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int byteRead = clientChannel.read(buffer);
            if (byteRead == -1) {
              System.out.println("Client disconnected: " + clientChannel.getRemoteAddress());
              clientChannel.close();
              continue;
            }
            buffer.flip();

            String request = new String(buffer.array(), 0, byteRead).trim();
            System.out.println("Received from " + clientChannel.getRemoteAddress() + ": " + request);
            requestHandler(clientChannel, request);
          }
          kIterator.remove();
        }

      }

    } catch (IOException e) {
      System.out.println("IOException: " + e.getMessage());
      e.printStackTrace();
    } finally {
    }
  }

  private static void requestHandler(SocketChannel clientChannel, String request) throws IOException {

    Parser<RESPrespoce> p = new RESPParser();

    try {
      p.parse(request);
    } catch (parseError e) {
      e.printStackTrace();
    }

    ByteBuffer responseBuffer = null;
    if (request.contains("PING")) {
      String responseString = "+PONG\r\n";
      responseBuffer = ByteBuffer.wrap(responseString.getBytes());

    } else if (request.contains("ECHO")) {
      String a = request.trim().substring("*2\r\n$4\r\nECHO\r\n$9\r\n".length());
      String responseString = "$" + a.length() + "\r\n" + a + "\r\n";
      responseBuffer = ByteBuffer.wrap(responseString.getBytes());
    }
    clientChannel.write(responseBuffer);

  }
}
