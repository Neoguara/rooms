package com.neoguara.rooms.event.infrastructure.web;

import com.neoguara.rooms.event.application.dtos.period.CreatePeriodRequest;
import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.application.dtos.period.UpdatePeriodRequest;
import com.neoguara.rooms.event.application.dtos.period.UpdatePeriodStatusRequest;
import com.neoguara.rooms.event.application.usecases.period.CreatePeriodUseCase;
import com.neoguara.rooms.event.application.usecases.period.DeletePeriodUseCase;
import com.neoguara.rooms.event.application.usecases.period.GetPeriodUseCase;
import com.neoguara.rooms.event.application.usecases.period.UpdatePeriodStatusUseCase;
import com.neoguara.rooms.event.application.usecases.period.UpdatePeriodUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Periods", description = """
        Catálogo de horários pré-definidos (ex: "Primeiro período", 08:10 às 10:20), usado pela \
        interface para preencher o horário de um evento. O período é só um atalho: não reserva sala \
        nem restringe o horário do evento, e cadastrá-lo não passa pelo fluxo de aprovação.""")
@RestController
@RequestMapping("/periods")
public class PeriodController {

    private final CreatePeriodUseCase createPeriodUseCase;
    private final GetPeriodUseCase getPeriodUseCase;
    private final UpdatePeriodUseCase updatePeriodUseCase;
    private final UpdatePeriodStatusUseCase updatePeriodStatusUseCase;
    private final DeletePeriodUseCase deletePeriodUseCase;

    public PeriodController(CreatePeriodUseCase createPeriodUseCase,
                            GetPeriodUseCase getPeriodUseCase,
                            UpdatePeriodUseCase updatePeriodUseCase,
                            UpdatePeriodStatusUseCase updatePeriodStatusUseCase,
                            DeletePeriodUseCase deletePeriodUseCase) {
        this.createPeriodUseCase = createPeriodUseCase;
        this.getPeriodUseCase = getPeriodUseCase;
        this.updatePeriodUseCase = updatePeriodUseCase;
        this.updatePeriodStatusUseCase = updatePeriodStatusUseCase;
        this.deletePeriodUseCase = deletePeriodUseCase;
    }

    @Operation(description = """
            Cadastra um novo período.
            Campos obrigatórios: `name`, `description`, `startTime`, `endTime` e `color`.
            `endTime` precisa ser posterior a `startTime`, e `color` precisa ser hexadecimal (`#1E88E5`).
            Dois períodos podem ter horários sobrepostos: grades diferentes convivem.""")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Período criado com sucesso"),
            @ApiResponse(responseCode = "422", description = "Dados inválidos (campo ausente, horário invertido ou cor fora do formato)")
    })
    @PostMapping
    public ResponseEntity<PeriodResponse> createPeriod(@RequestBody CreatePeriodRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createPeriodUseCase.execute(request));
    }

    @Operation(description = "Retorna todos os períodos cadastrados, ordenados pela hora de início.")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<List<PeriodResponse>> listPeriods() {
        return ResponseEntity.ok(getPeriodUseCase.findAll());
    }

    @Operation(description = "Retorna os dados de um período pelo seu ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Período encontrado"),
            @ApiResponse(responseCode = "404", description = "Período não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PeriodResponse> getPeriod(
            @Parameter(description = "ID do período") @PathVariable UUID id) {
        return ResponseEntity.ok(getPeriodUseCase.findById(id));
    }

    @Operation(description = """
            Atualiza nome, descrição, horário e cor do período.
            A atualização substitui todos os campos: `name`, `description`, `startTime`, `endTime` e
            `color` são obrigatórios. Não há campos opcionais — campos omitidos são tratados como
            nulos e resultam em 422.""")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Período atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Período não encontrado"),
            @ApiResponse(responseCode = "422", description = "Dados inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PeriodResponse> updatePeriod(
            @Parameter(description = "ID do período") @PathVariable UUID id,
            @RequestBody UpdatePeriodRequest request) {
        return ResponseEntity.ok(updatePeriodUseCase.execute(id, request));
    }

    @Operation(
            description = """
                    Altera o status do período. Campo obrigatório: `status`. Transições permitidas:
                    - **ACTIVE**: ativa um período INACTIVE.
                    - **INACTIVE**: esconde do seletor um período ACTIVE, sem perder o cadastro.

                    Transições inválidas retornam 422 (ex: alterar o status de um período já deletado).
                    Para remover use DELETE /periods/{id} (exige INACTIVE).
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Período não encontrado"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<PeriodResponse> updatePeriodStatus(
            @Parameter(description = "ID do período") @PathVariable UUID id,
            @RequestBody UpdatePeriodStatusRequest request) {
        return ResponseEntity.ok(updatePeriodStatusUseCase.execute(id, request.status()));
    }

    @Operation(description = "Remove um período (soft delete). O período deve estar com status INACTIVE antes de ser deletado; caso contrário retorna 422.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Período removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Período não encontrado"),
            @ApiResponse(responseCode = "422", description = "Período não está inativo")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePeriod(
            @Parameter(description = "ID do período") @PathVariable UUID id) {
        deletePeriodUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
