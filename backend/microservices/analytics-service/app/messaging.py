import json, os, threading, time
import pika
from sqlalchemy import String
from sqlalchemy.orm import Mapped, Session, mapped_column
from app.core.database import Base, engine

URL = os.getenv("RABBITMQ_URL", "amqp://guest:guest@localhost:5672/")

class AffectationRecue(Base):
    __tablename__ = "affectations_recues"
    projet_id: Mapped[str] = mapped_column(String(36), primary_key=True)
    id_etudiant: Mapped[str] = mapped_column(String(36), primary_key=True)
    id_equipe: Mapped[str] = mapped_column(String(36))
    nom_equipe: Mapped[str] = mapped_column(String(150))
    version_id: Mapped[str] = mapped_column(String(36))

def recevoir(channel, method, properties, body):
    data = json.loads(body)
    with Session(engine) as db:
        db.query(AffectationRecue).filter_by(projet_id=data["projetId"]).delete()
        for a in data["affectations"]:
            db.add(AffectationRecue(projet_id=data["projetId"], version_id=data["versionId"],
                                    id_etudiant=a["idEtudiant"], id_equipe=a["idEquipe"],
                                    nom_equipe=a["nomEquipe"]))
        db.commit()
    print("Affectations reçues :", len(data["affectations"]), flush=True)
    channel.basic_ack(method.delivery_tag)

def ecouter():
    while True:
        try:
            ch = pika.BlockingConnection(pika.URLParameters(URL)).channel()
            ch.exchange_declare("teamify.events", exchange_type="topic", durable=True)
            ch.queue_declare("analytics.affectations", durable=True)
            ch.queue_bind("analytics.affectations", "teamify.events", "affectations.publiees")
            ch.basic_consume("analytics.affectations", recevoir)
            ch.start_consuming()
        except Exception as error:
            print("RabbitMQ :", error, flush=True)
            time.sleep(5)

def demarrer():
    threading.Thread(target=ecouter, daemon=True).start()