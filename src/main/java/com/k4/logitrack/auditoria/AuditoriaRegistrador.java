package com.k4.logitrack.auditoria;

import com.k4.logitrack.model.Auditoria;
import com.k4.logitrack.model.enums.TipoOperacion;
import com.k4.logitrack.repository.AuditoriaRepository;
import com.k4.logitrack.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Convierte las fotos a JSON con Jackson y guarda el registro al confirmarse la transacción, en
 * una transacción nueva (REQUIRES_NEW).
 *
 * Guarda el registro de auditoria. Dos reglas importantes:
 */
//1. Solo se guarda si la transaccion principal se confirma (afterCommit): si un movimiento
//   falla por stock insuficiente, no quedan auditorias de cambios que nunca ocurrieron.
//2. Se guarda en una transaccion nueva, porque la principal ya termino.
@Component
@RequiredArgsConstructor
public class AuditoriaRegistrador {
    private final AuditoriaRepository auditoriaRepository;
    private final ObjectMapper objectMapper;
    private final UsuarioActual usuarioActual;
    private final PlatformTransactionManager transactionManager;

    public void registrar(TipoOperacion tipo, String entidad, Object entidadId,
                          Map<String, Object> antes, Map<String, Object> despues) {
        Auditoria auditoria = new Auditoria();
        auditoria.setTipoOperacion(tipo);
        auditoria.setFechaHora(LocalDateTime.now());
        //Correo del usuario logueado; "sistema" si no hay sesion (ej. el admin inicial al arrancar)
        String correo = usuarioActual.correo();
        auditoria.setUsuario(correo != null ? correo : "sistema");
        auditoria.setEntidad(entidad);
        //Con IDENTITY el id ya existe en @PostPersist porque MySQL lo genera al insertar
        auditoria.setEntidadId(entidadId instanceof Number n ? n.longValue() : null);
        //Jackson convierte el Map a texto JSON
        auditoria.setValoresAnteriores(antes == null ? null : objectMapper.writeValueAsString(antes));
        auditoria.setValoresNuevos(despues == null ? null : objectMapper.writeValueAsString(despues));

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    guardarEnTransaccionNueva(auditoria);
                }
            });
        } else {
            guardarEnTransaccionNueva(auditoria);
        }
    }

    private void guardarEnTransaccionNueva(Auditoria auditoria) {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        tx.executeWithoutResult(status -> auditoriaRepository.save(auditoria));
    }
}
