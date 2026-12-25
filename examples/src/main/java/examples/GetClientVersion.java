package examples;

import io.emeraldpay.etherjar.rpc.Commands;
import io.emeraldpay.etherjar.rpc.DefaultRpcClient;
import io.emeraldpay.etherjar.rpc.FuturesRpcClient;
import io.emeraldpay.etherjar.rpc.http.HttpRpcTransport;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class GetClientVersion {
    public static void main(String[] args)
            throws URISyntaxException, IOException, ExecutionException, InterruptedException {

        try (HttpRpcTransport trans = HttpRpcTransport.newBuilder().connectTo("http://127.0.0.1:8545").build()) {
            FuturesRpcClient client = new DefaultRpcClient(trans);
            Future<String> req = client.execute(Commands.web3().clientVersion());

            System.out.println(String.format("Client version: %s", req.get()));
        }
    }
}
