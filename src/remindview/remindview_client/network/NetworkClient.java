package remindview.remindview_client.network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import remindview.remindview_common.protocol.Request;
import remindview.remindview_common.protocol.Response;

//서버와 소켓으로 연결해 Request를 보내고 Response를 받는 클래스. 프로그램에서 하나만 쓴다
public class NetworkClient implements AutoCloseable {

    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;

    public NetworkClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized Response send(Request request) throws IOException {
        out.writeObject(request);
        out.flush();
        out.reset();
        
        try {
            return (Response) in.readObject();
        }
        catch (ClassNotFoundException e) {
            throw new IOException("서버 응답을 해석할 수 없습니다.", e);
        }
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}