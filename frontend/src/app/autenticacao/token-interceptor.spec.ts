import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { API_URL } from '../api/api-url';
import { AutenticacaoService } from './autenticacao-service';
import { Sessao } from './modelos';
import { tokenInterceptor } from './token-interceptor';

const SESSAO: Sessao = {
  token: 'token-da-ana',
  usuario: { id: 1, nome: 'Ana', email: 'ana@teste.local', perfil: 'PROFESSOR' },
};

describe('login e tokenInterceptor', () => {
  let http: HttpClient;
  let servidor: HttpTestingController;
  let autenticacao: AutenticacaoService;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'entrar', children: [] }]),
        provideHttpClient(withInterceptors([tokenInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    servidor = TestBed.inject(HttpTestingController);
    autenticacao = TestBed.inject(AutenticacaoService);
  });

  function entrar(): void {
    autenticacao.entrar({ email: 'ana@teste.local', senha: 'senha-segura' }).subscribe();
    servidor.expectOne(`${API_URL}/auth/login`).flush(SESSAO);
  }

  it('guarda quem entrou e apaga ao sair', () => {
    entrar();
    expect(autenticacao.usuario()?.nome).toBe('Ana');
    expect(sessionStorage.length).toBe(1);

    autenticacao.sair();
    expect(autenticacao.usuario()).toBeNull();
    expect(sessionStorage.length).toBe(0);
  });

  it('envia o token para a API, mas não para outros sites', () => {
    entrar();
    http.get(`${API_URL}/alunos`).subscribe();
    http.get('https://outro-site.example/dados').subscribe();

    expect(servidor.expectOne(`${API_URL}/alunos`).request.headers.get('Authorization')).toBe('Bearer token-da-ana');
    expect(servidor.expectOne('https://outro-site.example/dados').request.headers.has('Authorization')).toBe(false);
  });

  it('encerra a sessão quando o token vence', () => {
    entrar();
    http.get(`${API_URL}/alunos`).subscribe({ error: () => undefined });
    servidor.expectOne(`${API_URL}/alunos`).flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(autenticacao.usuario()).toBeNull();
  });
});
