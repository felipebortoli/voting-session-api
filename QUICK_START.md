# 🚀 Guia Rápido de Execução

## Problema Resolvido ✅

**Erro Original**: Incompatibilidade de versões entre Spring Boot 4.0.1 e Spring Cloud OpenFeign

**Solução**: Downgrade para versões estáveis e compatíveis:
- Spring Boot: 4.0.1 → **3.3.6**
- Spring Cloud: 2023.0.3 (compatível)
- Spring Cloud OpenFeign: gerenciado pelo BOM

## Passo a Passo para Executar

### 1️⃣ Iniciar Infraestrutura (PostgreSQL + Kafka)

```bash
docker-compose up -d
```

**Aguarde ~30 segundos** para todos os serviços ficarem prontos.

Verificar status:
```bash
docker-compose ps
```

Você deve ver:
- ✅ voting-session-postgres (healthy)
- ✅ voting-session-kafka (healthy)
- ✅ voting-session-zookeeper (running)
- ✅ voting-session-kafka-ui (running)

### 2️⃣ Executar a Aplicação

```bash
./gradlew bootRun
```

**Aguarde a mensagem**:
```
Started VotingSessionApiApplication in X.XXX seconds
```

### 3️⃣ Verificar se está funcionando

Abra o navegador em:
- 🌐 **Swagger UI**: http://localhost:8080/swagger-ui.html
- 💚 **Health Check**: http://localhost:8080/actuator/health
- 📊 **Kafka UI**: http://localhost:8090

## Teste Rápido via cURL

### Criar uma Agenda
```bash
curl -X POST http://localhost:8080/api/v1/agendas \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Aprovação da nova política de home office",
    "description": "Votação sobre a implementação de 3 dias de home office por semana"
  }'
```

**Resposta esperada**:
```json
{
  "id": 1,
  "title": "Aprovação da nova política de home office",
  "description": "Votação sobre a implementação de 3 dias de home office por semana",
  "createdAt": "2026-01-22T10:00:00"
}
```

### Abrir Sessão de Votação
```bash
curl -X POST http://localhost:8080/api/v1/agendas/1/sessions \
  -H "Content-Type: application/json" \
  -d '{"durationMinutes": 5}'
```

### Registrar Voto
```bash
curl -X POST http://localhost:8080/api/v1/sessions/1/votes \
  -H "Content-Type: application/json" \
  -d '{
    "associateCpf": "12345678901",
    "voteType": "YES"
  }'
```

### Ver Resultado
```bash
curl http://localhost:8080/api/v1/agendas/1/sessions/1/result
```

## Executar Testes

```bash
./gradlew test
```

## Parar a Aplicação

- **Aplicação**: `Ctrl+C` no terminal
- **Infraestrutura**: `docker-compose down`

## Troubleshooting

### Porta 8080 já está em uso

```bash
# Descobrir o processo
lsof -i :8080

# Matar o processo
kill -9 <PID>
```

Ou altere a porta em `application.properties`:
```properties
server.port=8081
```

### PostgreSQL não conecta

```bash
# Reiniciar o container
docker-compose restart postgres

# Ver logs
docker-compose logs postgres
```

### Kafka não conecta

```bash
# Kafka demora ~1 minuto para inicializar
# Aguarde e tente novamente

# Ver logs
docker-compose logs kafka
```

### Erro ao compilar

```bash
# Limpar e recompilar
./gradlew clean build
```

## Versões Usadas ✅

- ☕ **Java**: 21
- 🍃 **Spring Boot**: 3.3.6
- ☁️ **Spring Cloud**: 2023.0.3
- 🔌 **Spring Cloud OpenFeign**: (gerenciado pelo BOM)
- 🐘 **PostgreSQL**: 16
- 📨 **Kafka**: 7.5.0

## Acessos Rápidos

| Serviço | URL | Descrição |
|---------|-----|-----------|
| API Swagger | http://localhost:8080/swagger-ui.html | Documentação interativa |
| Health Check | http://localhost:8080/actuator/health | Status da aplicação |
| Kafka UI | http://localhost:8090 | Interface do Kafka |
| PostgreSQL | localhost:5432 | user: postgres / pass: postgres |

## Features Implementadas

✅ Cadastro de pautas  
✅ Abertura de sessões de votação  
✅ Registro de votos (Sim/Não)  
✅ Contabilização automática  
✅ Validação de CPF via API externa (Feign)  
✅ Publicação de resultados no Kafka  
✅ Fechamento automático de sessões  
✅ Documentação OpenAPI/Swagger  
✅ Testes automatizados  

## Próximos Passos

1. Explorar a API via Swagger UI
2. Testar os endpoints com Postman (importar `postman_collection.json`)
3. Monitorar mensagens Kafka na UI (porta 8090)
4. Ler a documentação completa em `README.md`

---

**Aplicação pronta para uso!** 🎉
