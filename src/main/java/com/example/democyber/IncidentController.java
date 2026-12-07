package com.example.democyber;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    public enum Severity { LOW, MEDIUM, HIGH }

    public record Incident(long id, String title, Severity severity, boolean closed) { }

    public record NewIncident(String title, Severity severity) { }

    // Les données restent en mémoire : elles sont perdues au redémarrage
    private final Map<Long, Incident> incidents = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    @GetMapping
    public List<Incident> list() {
        return incidents.values().stream()
                .sorted(Comparator.comparingLong(Incident::id))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incident add(@RequestBody NewIncident request) {
        String title = request.title() == null ? "" : request.title().strip();
        if (title.isEmpty() || title.length() > 120 || request.severity() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre ou gravité invalide");
        }
        long id = nextId.incrementAndGet();
        Incident incident = new Incident(id, title, request.severity(), false);
        incidents.put(id, incident);
        return incident;
    }

    @PatchMapping("/{id}/close")
    public Incident close(@PathVariable long id) {
        Incident closed = incidents.computeIfPresent(id,
                (key, old) -> new Incident(old.id(), old.title(), old.severity(), true));
        if (closed == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident introuvable");
        }
        return closed;
    }
}
