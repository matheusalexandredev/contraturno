package br.com.contraturno.aula;

import br.com.contraturno.aluno.Aluno;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "aula")
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // O professor não se repete aqui: chegamos a ele pelo aluno.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @Column(nullable = false)
    private Instant inicio;

    @Column(nullable = false)
    private Instant fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAula status;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    protected Aula() {
    }

    public Aula(Aluno aluno, Instant inicio, Instant fim, String observacoes) {
        this.aluno = aluno;
        this.inicio = inicio;
        this.fim = fim;
        this.observacoes = observacoes;
        this.status = StatusAula.AGENDADA;
    }

    public void atualizar(Aluno aluno, Instant inicio, Instant fim, String observacoes) {
        this.aluno = aluno;
        this.inicio = inicio;
        this.fim = fim;
        this.observacoes = observacoes;
    }

    public void alterarStatus(StatusAula status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Instant getInicio() {
        return inicio;
    }

    public Instant getFim() {
        return fim;
    }

    public StatusAula getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
    }
}
