# 🚌 Monitoramento Inteligente de Lotação de Ônibus

Aplicativo mobile desenvolvido para acompanhar, em tempo real, a lotação de um ônibus utilizando dados provenientes de um sistema de visão computacional baseado em **YOLO**.

O aplicativo recebe os dados através de uma **API REST**, permitindo visualizar a quantidade atual de passageiros, capacidade do veículo, percentual de ocupação e status da lotação.

---

## 📱 Sobre o projeto

O sistema foi desenvolvido para facilitar o acompanhamento da ocupação de ônibus por meio de Inteligência Artificial e visão computacional.

Uma câmera captura imagens do interior do ônibus e um sistema Python utilizando YOLO realiza a detecção e contagem das pessoas.

Os dados são enviados para uma API, que funciona como intermediária entre o sistema de detecção e o aplicativo.

### Fluxo do sistema

```text
📷 Câmera
   ↓
🤖 Python + YOLO
   ↓
👥 Detecção e contagem de pessoas
   ↓
🌐 API REST
   ↓
📱 Aplicativo Mobile
```

O aplicativo consulta a API automaticamente a cada **2 segundos**, permitindo acompanhar as alterações na lotação praticamente em tempo real.

---

## 🚦 Status de lotação

A ocupação do ônibus é classificada de acordo com sua capacidade:

| Ocupação   | Status                 |
| ---------- | ---------------------- |
| 0% – 50%   | 🟢 LIVRE               |
| 51% – 80%  | 🟡 MODERADO            |
| 81% – 100% | 🔴 LOTADO              |
| > 100%     | 🔴 CAPACIDADE EXCEDIDA |

Exemplo:

```text
Pessoas: 35/40
Lotação: 87,5%
Status: LOTADO
```

---

## 🔌 API

O aplicativo utiliza uma API REST para obter os dados de lotação.

### Endpoint

```text
GET /api/public/lotacao
```

### URL

```text
https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/api/public/lotacao
```

### Exemplo de resposta

```json
{
  "pessoas": 35,
  "capacidade": 40,
  "lotacao": 87.5,
  "status": "LOTADO",
  "atualizadoEm": "2026-08-27T20:21:01.450Z"
}
```

O aplicativo utiliza os seguintes campos:

* `pessoas` — quantidade de pessoas detectadas;
* `capacidade` — capacidade máxima do ônibus;
* `lotacao` — percentual de ocupação;
* `status` — classificação da lotação;
* `atualizadoEm` — data e hora da última atualização.

---

## 🔄 Atualização dos dados

O aplicativo realiza consultas periódicas à API.

```text
APP
 ↓
GET /api/public/lotacao
 ↓
API
 ↓
Dados atuais
 ↓
APP atualiza a interface
 ↓
Aguarda 2 segundos
 ↓
Repete
```

Não é necessário atualizar a tela manualmente.

---

## 📊 Funcionalidades

* Visualização da quantidade de passageiros;
* Visualização da capacidade do ônibus;
* Percentual de ocupação;
* Classificação do nível de lotação;
* Atualização automática dos dados;
* Indicador de conexão;
* Identificação da última atualização;
* Tratamento de falhas de conexão;
* Interface otimizada para dispositivos móveis;
* Estrutura preparada para futuras expansões.

---

## 🧠 Inteligência Artificial

A contagem de passageiros é realizada externamente ao aplicativo através de um sistema Python utilizando o modelo **YOLO11**.

O modelo identifica pessoas presentes nos frames capturados pela câmera.

O aplicativo não realiza a detecção de pessoas diretamente. Sua função é consumir e apresentar os dados produzidos pelo sistema de visão computacional.

---

## 🏗️ Arquitetura

```text
┌───────────────┐
│    Câmera     │
│     Redmi     │
└───────┬───────┘
        │
        ▼
┌───────────────┐
│ Python + YOLO │
│ Visão Comput. │
└───────┬───────┘
        │
        │ POST
        ▼
┌───────────────┐
│   API REST    │
└───────┬───────┘
        │
        │ GET
        ▼
┌───────────────┐
│  Aplicativo   │
│    Mobile     │
└───────────────┘
```

---

## 🧪 Teste da API

Para testar o aplicativo sem utilizar o sistema YOLO, é possível enviar dados manualmente para a API.

### 🟢 Livre

```bash
curl -X POST "https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/api/public/lotacao" -H "Content-Type: application/json" -d '{"pessoas":10,"capacidade":40,"lotacao":25,"status":"LIVRE"}'
```

### 🟡 Moderado

```bash
curl -X POST "https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/api/public/lotacao" -H "Content-Type: application/json" -d '{"pessoas":25,"capacidade":40,"lotacao":62.5,"status":"MODERADO"}'
```

### 🔴 Lotado

```bash
curl -X POST "https://project--bd20e6c8-95d5-4277-bf1f-ebe6b57911fd-dev.lovable.app/api/public/lotacao" -H "Content-Type: application/json" -d '{"pessoas":35,"capacidade":40,"lotacao":87.5,"status":"LOTADO"}'
```

---

## 🚀 Objetivos futuros

O projeto pode ser expandido para incluir:

* Monitoramento de múltiplos ônibus;
* Diferentes linhas e itinerários;
* Localização GPS dos veículos;
* Histórico real de lotação;
* Previsão de lotação utilizando Machine Learning;
* Notificações aos usuários;
* Estimativa de tempo de chegada;
* Integração com sistemas de transporte público;
* Dashboard administrativo;
* Armazenamento histórico dos dados.

---

## 👨‍💻 Projeto

Projeto acadêmico desenvolvido com foco em **Inteligência Artificial, Visão Computacional, IoT e mobilidade urbana**.

O objetivo é utilizar tecnologia para melhorar a experiência dos passageiros e fornecer informações mais precisas sobre a ocupação do transporte público.

## ============================================================================================================

# 🚌 LotaBus

**Smart bus occupancy monitoring system using computer vision and artificial intelligence.**

**LotaBus** is an application developed to help monitor bus occupancy through a camera. The system uses artificial intelligence to analyze images and identify the number of people present in the monitored area.

The goal is to transform a regular camera into an occupancy monitoring tool, presenting information in a simple, visual, and intuitive way.

## 🎯 Objective

The project aims to make it easier to monitor bus occupancy and provide information that can assist in transportation-related decision-making.

### Main objectives

* 📷 Monitor the bus through a camera;
* 👥 Detect and count people;
* 🚌 Estimate the occupancy level;
* 📊 Display information through an intuitive interface;
* ⚡ Enable real-time monitoring;
* 📱 Allow the system to be used on mobile devices.

## 🚀 How it works

The basic operation of LotaBus can be represented by the following flow:

```text
📷 Camera
   ↓
🎥 Video capture
   ↓
🤖 Artificial Intelligence analysis
   ↓
👥 People detection
   ↓
🔢 Counting
   ↓
🚌 Occupancy estimation
   ↓
📊 Interface display
```

The camera captures the monitored environment and the system analyzes video frames to identify the people present.

Based on the number of detected people, the system can determine the bus occupancy level.

## 🖥️ Interface

The LotaBus interface was designed with simplicity and ease of use in mind.

The most important information is presented visually, allowing users to quickly monitor the current bus occupancy status.

## 🛠️ Technologies

The project uses modern technologies for web application development and artificial intelligence integration.

* JavaScript / TypeScript
* React
* Vite
* HTML5
* CSS
* Node.js
* npm
* Artificial Intelligence
* Computer Vision

> Technologies may be updated as the project evolves.

## 🌐 Live Application

The web version of LotaBus is available at:

https://lotabus.lovable.app

## 📱 Android Application

LotaBus can be prepared to run on Android devices, allowing the application to be installed and used directly on smartphones and tablets.

## 💻 Installation and Development

### Prerequisites

Before running the project, make sure you have:

* Node.js installed;
* npm installed;
* Git installed.

### 1. Clone the repository

```bash
git clone <REPOSITORY-URL>
```

### 2. Navigate to the project directory

```bash
cd <REPOSITORY-NAME>
```

### 3. Install dependencies

```bash
npm install
```

### 4. Run the project

```bash
npm run dev
```

After starting the project, the terminal will display the local address where the application can be accessed.

## 🧠 Artificial Intelligence

Artificial intelligence is one of the main components of LotaBus.

The system uses image analysis to identify people in the monitored area and use this information to estimate bus occupancy.

The process can be summarized as follows:

```text
Video
  ↓
Image processing
  ↓
People detection
  ↓
Counting
  ↓
Occupancy analysis
  ↓
Occupancy classification
```

## 🔒 Privacy

Since the system works with images of people, its use should take privacy and data protection into consideration.

It is recommended to avoid unnecessary storage of captured images and to use the system in accordance with applicable laws and regulations.

## 📌 Project Status

🚧 **In development**

LotaBus is still under development, and new features may be added as the project evolves.

## 🤝 Contributing

Contributions are welcome.

To contribute to the project:

1. Fork the repository;
2. Create a new branch:

```bash
git checkout -b my-feature
```

3. Make your changes;
4. Commit your changes:

```bash
git commit -m "Add new feature"
```

5. Push your changes:

```bash
git push origin my-feature
```

6. Open a Pull Request.

## 📄 License

This project is currently under development. License information will be added later.

---

## 🚌 LotaBus

**Technology and artificial intelligence for smarter transportation.**


