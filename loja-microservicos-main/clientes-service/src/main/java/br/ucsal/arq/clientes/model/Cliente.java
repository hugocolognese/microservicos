package br.ucsal.arq.clientes.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nome;
    @Column(nullable = false, unique = true)
    private String email;
    private String telefone;

    protected Cliente() {}

    public Cliente(String nome, String email, String telefone) {
        this.nome = nome; this.email = email; this.telefone = telefone;
    }

    public void atualizar(String nome, String email, String telefone) {
        this.nome = nome; this.email = email; this.telefone = telefone;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
}
