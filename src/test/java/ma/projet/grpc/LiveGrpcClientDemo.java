package ma.projet.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import ma.projet.grpc.stubs.CompteRequest;
import ma.projet.grpc.stubs.CompteServiceGrpc;
import ma.projet.grpc.stubs.GetAllComptesRequest;
import ma.projet.grpc.stubs.GetAllComptesResponse;
import ma.projet.grpc.stubs.GetCompteByIdRequest;
import ma.projet.grpc.stubs.GetCompteByIdResponse;
import ma.projet.grpc.stubs.GetTotalSoldeRequest;
import ma.projet.grpc.stubs.GetTotalSoldeResponse;
import ma.projet.grpc.stubs.SaveCompteRequest;
import ma.projet.grpc.stubs.SaveCompteResponse;
import ma.projet.grpc.stubs.TypeCompte;

import java.util.concurrent.TimeUnit;

/**
 * Client gRPC autonome pour tester automatiquement le serveur actif sur localhost:9090.
 */
public class LiveGrpcClientDemo {

    public static void main(String[] args) throws InterruptedException {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 9090;

        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();

        try {
            CompteServiceGrpc.CompteServiceBlockingStub stub = CompteServiceGrpc.newBlockingStub(channel);

            System.out.println("=== 1. SaveCompte (COURANT, 1500.0) ===");
            SaveCompteResponse saved1 = stub.saveCompte(SaveCompteRequest.newBuilder()
                    .setCompte(CompteRequest.newBuilder()
                            .setSolde(1500.0f)
                            .setDateCreation("2026-12-09")
                            .setType(TypeCompte.COURANT)
                            .build())
                    .build());
            System.out.println(saved1.getCompte());

            System.out.println("=== 2. SaveCompte (EPARGNE, 3500.0) ===");
            SaveCompteResponse saved2 = stub.saveCompte(SaveCompteRequest.newBuilder()
                    .setCompte(CompteRequest.newBuilder()
                            .setSolde(3500.0f)
                            .setDateCreation("2026-12-09")
                            .setType(TypeCompte.EPARGNE)
                            .build())
                    .build());
            System.out.println(saved2.getCompte());

            System.out.println("=== 3. AllComptes ===");
            GetAllComptesResponse allResponse = stub.allComptes(GetAllComptesRequest.getDefaultInstance());
            System.out.println("Nombre de comptes: " + allResponse.getComptesCount());
            allResponse.getComptesList().forEach(c -> System.out.println(" - id=" + c.getId()
                    + ", solde=" + c.getSolde()
                    + ", dateCreation=" + c.getDateCreation()
                    + ", type=" + c.getType()));

            System.out.println("=== 4. CompteById ===");
            GetCompteByIdResponse byIdResponse = stub.compteById(GetCompteByIdRequest.newBuilder()
                    .setId(saved1.getCompte().getId())
                    .build());
            System.out.println(byIdResponse.getCompte());

            System.out.println("=== 5. TotalSolde ===");
            GetTotalSoldeResponse statsResponse = stub.totalSolde(GetTotalSoldeRequest.getDefaultInstance());
            System.out.println("count=" + statsResponse.getStats().getCount()
                    + ", sum=" + statsResponse.getStats().getSum()
                    + ", average=" + statsResponse.getStats().getAverage());

            System.out.println("=== 6. CompteById (ID inexistant -> NOT_FOUND) ===");
            try {
                stub.compteById(GetCompteByIdRequest.newBuilder().setId("id-inexistant").build());
            } catch (StatusRuntimeException e) {
                System.out.println("Statut attendu: " + e.getStatus().getCode()
                        + " (" + e.getStatus().getDescription() + ")");
            }
        } finally {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}
