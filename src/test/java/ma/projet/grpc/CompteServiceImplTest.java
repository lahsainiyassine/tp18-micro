package ma.projet.grpc;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import ma.projet.grpc.controllers.CompteServiceImpl;
import ma.projet.grpc.repositories.CompteRepository;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {"grpc.server.port=-1"}
)
class CompteServiceImplTest {

    @Autowired
    private CompteServiceImpl compteServiceImpl;

    @Autowired
    private CompteRepository compteRepository;

    private Server inProcessServer;
    private ManagedChannel channel;
    private CompteServiceGrpc.CompteServiceBlockingStub blockingStub;

    @BeforeEach
    void setUp() throws IOException {
        compteRepository.deleteAll();

        String serverName = InProcessServerBuilder.generateName();
        inProcessServer = InProcessServerBuilder.forName(serverName)
                .directExecutor()
                .addService(compteServiceImpl)
                .build()
                .start();

        channel = InProcessChannelBuilder.forName(serverName)
                .directExecutor()
                .build();

        blockingStub = CompteServiceGrpc.newBlockingStub(channel);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        if (channel != null) {
            channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
        if (inProcessServer != null) {
            inProcessServer.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void testSaveAndQueryComptesViaGrpc() {
        SaveCompteResponse saved1 = blockingStub.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(1500.0f)
                        .setDateCreation("2026-12-09")
                        .setType(TypeCompte.COURANT)
                        .build())
                .build());

        SaveCompteResponse saved2 = blockingStub.saveCompte(SaveCompteRequest.newBuilder()
                .setCompte(CompteRequest.newBuilder()
                        .setSolde(3500.0f)
                        .setDateCreation("2026-12-09")
                        .setType(TypeCompte.EPARGNE)
                        .build())
                .build());

        assertFalse(saved1.getCompte().getId().isBlank());
        assertEquals(1500.0f, saved1.getCompte().getSolde(), 0.001f);
        assertEquals(TypeCompte.COURANT, saved1.getCompte().getType());

        GetAllComptesResponse allResponse = blockingStub.allComptes(GetAllComptesRequest.getDefaultInstance());
        assertEquals(2, allResponse.getComptesCount());

        GetCompteByIdResponse byIdResponse = blockingStub.compteById(GetCompteByIdRequest.newBuilder()
                .setId(saved2.getCompte().getId())
                .build());
        assertEquals(3500.0f, byIdResponse.getCompte().getSolde(), 0.001f);
        assertEquals(TypeCompte.EPARGNE, byIdResponse.getCompte().getType());

        GetTotalSoldeResponse statsResponse = blockingStub.totalSolde(GetTotalSoldeRequest.getDefaultInstance());
        assertEquals(2, statsResponse.getStats().getCount());
        assertEquals(5000.0f, statsResponse.getStats().getSum(), 0.001f);
        assertEquals(2500.0f, statsResponse.getStats().getAverage(), 0.001f);
    }

    @Test
    void testCompteByIdNotFoundReturnsNotFoundStatus() {
        StatusRuntimeException exception = assertThrows(StatusRuntimeException.class, () ->
                blockingStub.compteById(GetCompteByIdRequest.newBuilder()
                        .setId("id-inexistant")
                        .build()));

        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }
}
