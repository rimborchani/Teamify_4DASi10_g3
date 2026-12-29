"""Communication asynchrone : ML publie ses événements dans RabbitMQ (producteur).

Le producteur déclare seulement l'exchange. Chaque consommateur déclare sa propre queue.
"""
import json
import logging
import os
import uuid
from datetime import datetime, timezone

import pika

log = logging.getLogger("groups.evenements")

EXCHANGE = "teamify.events"
CLE = "groupes.generes"


def publier_groupes_generes(generation):
    """Annoncer que des groupes ont été générés, sans attendre les consommateurs."""
    evenement = {
        "eventId": str(uuid.uuid4()),
        "eventType": "GroupesGeneres",
        "occurredAt": datetime.now(timezone.utc).isoformat(),
        "generationId": generation.id,
        "idClasse": generation.id_classe,
        "idCours": generation.id_cours,
        "cours": generation.cours,
        "nombreEtudiants": generation.nombre_etudiants,
        "nombreGroupes": generation.nombre_groupes,
        "groupes": [
            {"numero": g.numero, "etudiantIds": [m.id_etudiant for m in g.membres.all()]}
            for g in generation.groupes.prefetch_related("membres")],
    }
    try:
        parametres = pika.URLParameters(
            os.getenv("RABBITMQ_URL", "amqp://awd:awd@localhost:5672/%2F"))
        parametres.socket_timeout = 2  # RabbitMQ arrêté : échouer vite
        parametres.blocked_connection_timeout = 5
        connexion = pika.BlockingConnection(parametres)
        try:
            canal = connexion.channel()
            canal.exchange_declare(EXCHANGE, exchange_type="topic", durable=True)
            canal.basic_publish(
                exchange=EXCHANGE, routing_key=CLE,
                body=json.dumps(evenement, ensure_ascii=False).encode("utf-8"),
                properties=pika.BasicProperties(
                    content_type="application/json", content_encoding="utf-8",
                    delivery_mode=2,  # message conservé si RabbitMQ redémarre
                    message_id=evenement["eventId"], type=evenement["eventType"]))
        finally:
            connexion.close()
        print(f"Événement publié : {CLE} (génération {generation.id})")
    except (pika.exceptions.AMQPError, OSError) as e:
        # Les groupes sont déjà enregistrés : une panne de RabbitMQ ne doit pas les annuler
        log.error("Événement %s non publié, RabbitMQ indisponible : %r", CLE, e)