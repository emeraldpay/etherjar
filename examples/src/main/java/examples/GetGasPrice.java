package examples;

import io.emeraldpay.etherjar.domain.Wei;
import io.emeraldpay.etherjar.rpc.Commands;
import io.emeraldpay.etherjar.rpc.DefaultRpcClient;
import io.emeraldpay.etherjar.rpc.FuturesRpcClient;
import io.emeraldpay.etherjar.rpc.http.HttpRpcTransport;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class GetGasPrice {

    public static void main(String[] args)
            throws URISyntaxException, IOException, ExecutionException, InterruptedException {

        try (HttpRpcTransport trans = HttpRpcTransport.newBuilder().connectTo("http://127.0.0.1:8545").build()) {
            FuturesRpcClient client = new DefaultRpcClient(trans);
            Future<Wei> req = client.execute(Commands.eth().getGasPrice());

            System.out.println(String.format("Gas Price: %s Ether", req.get().toEthers(12)));
        }
    }
}
