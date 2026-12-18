package ma.projet.grpc.controllers;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import ma.projet.grpc.services.CompteService;
import ma.projet.grpc.stubs.Compte;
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
import ma.projet.grpc.stubs.SoldeStats;
import ma.projet.grpc.stubs.TypeCompte;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

/**
 * Implémentation du service gRPC CompteService s'appuyant sur la couche CompteService.
 */
@GrpcService
public class CompteServiceImpl extends CompteServiceGrpc.CompteServiceImplBase {

    private final CompteService compteService;

    public CompteServiceImpl(CompteService compteService) {
        this.compteService = compteService;
    }

    @Override
    public void allComptes(GetAllComptesRequest request, StreamObserver<GetAllComptesResponse> responseObserver) {
        List<Compte> comptes = compteService.findAllComptes().stream()
                .map(this::toGrpcCompte)
                .toList();

        responseObserver.onNext(GetAllComptesResponse.newBuilder()
                .addAllComptes(comptes)
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void compteById(GetCompteByIdRequest request, StreamObserver<GetCompteByIdResponse> responseObserver) {
        ma.projet.grpc.entities.Compte compte = compteService.findCompteById(request.getId());
        if (compte == null) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Compte non trouvé : " + request.getId())
                    .asRuntimeException());
            return;
        }

        responseObserver.onNext(GetCompteByIdResponse.newBuilder()
                .setCompte(toGrpcCompte(compte))
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void totalSolde(GetTotalSoldeRequest request, StreamObserver<GetTotalSoldeResponse> responseObserver) {
        List<ma.projet.grpc.entities.Compte> comptes = compteService.findAllComptes();
        int count = comptes.size();
        float sum = 0f;
        for (ma.projet.grpc.entities.Compte compte : comptes) {
            sum += compte.getSolde();
        }
        float average = count > 0 ? sum / count : 0f;

        SoldeStats stats = SoldeStats.newBuilder()
                .setCount(count)
                .setSum(sum)
                .setAverage(average)
                .build();

        responseObserver.onNext(GetTotalSoldeResponse.newBuilder()
                .setStats(stats)
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void saveCompte(SaveCompteRequest request, StreamObserver<SaveCompteResponse> responseObserver) {
        CompteRequest compteReq = request.getCompte();
        if (compteReq.getType() == TypeCompte.UNRECOGNIZED) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Type de compte invalide")
                    .asRuntimeException());
            return;
        }

        ma.projet.grpc.entities.Compte compte = new ma.projet.grpc.entities.Compte();
        compte.setSolde(compteReq.getSolde());
        compte.setDateCreation(compteReq.getDateCreation());
        compte.setType(compteReq.getType().name());

        ma.projet.grpc.entities.Compte savedCompte = compteService.saveCompte(compte);

        responseObserver.onNext(SaveCompteResponse.newBuilder()
                .setCompte(toGrpcCompte(savedCompte))
                .build());
        responseObserver.onCompleted();
    }

    private Compte toGrpcCompte(ma.projet.grpc.entities.Compte entity) {
        return Compte.newBuilder()
                .setId(entity.getId())
                .setSolde(entity.getSolde())
                .setDateCreation(entity.getDateCreation() != null ? entity.getDateCreation() : "")
                .setType(TypeCompte.valueOf(entity.getType()))
                .build();
    }
}
