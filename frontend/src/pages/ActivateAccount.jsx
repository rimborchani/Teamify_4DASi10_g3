import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Auth.css';
import Logo from '../components/Logo';
import { demanderCode, confirmerActivation } from '../services/authApi';

const ActivateAccount = () => {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [erreur, setErreur] = useState('');
  const [message, setMessage] = useState('');
  const [chargement, setChargement] = useState(false);
  const [formData, setFormData] = useState({
    lastName: '',
    firstName: '',
    email: '',
    generatedId: '',
    password: '',
    confirmPassword: '',
    acceptTerms: false,
  });

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData((prev) => ({ ...prev, [name]: type === 'checkbox' ? checked : value }));
  };

  const executer = async (action) => {
    setErreur('');
    setChargement(true);
    try {
      await action();
    } catch (e) {
      setErreur(e.message);
    } finally {
      setChargement(false);
    }
  };

  const handleStep1Submit = (e) => {
    e.preventDefault();
    executer(async () => {
      const r = await demanderCode(formData.lastName, formData.firstName, formData.email);
      setMessage(r.message);
      setStep(2);
    });
  };

  const handleStep2Submit = (e) => {
    e.preventDefault();
    if (formData.password !== formData.confirmPassword) {
      setErreur('Les mots de passe ne correspondent pas.');
      return;
    }
    executer(async () => {
      await confirmerActivation(formData.email, formData.generatedId, formData.password);
      navigate('/login');
    });
  };

  const champ = (name, label, type = 'text', extra = {}) => (
    <div className="input-group">
      <label htmlFor={name}>{label}</label>
      <input
        type={type}
        id={name}
        name={name}
        value={formData[name]}
        onChange={handleChange}
        required
        {...extra}
      />
    </div>
  );

  return (
    <div className="auth-container">
      <div className="auth-banner">
        <div className="banner-content">
          <div className="logo-container">
            <Logo size={54} />
          </div>
          <h1 className="banner-title">
            Activation de votre <br /> compte académique
          </h1>
          <p className="banner-subtitle">
            Validation rapide en deux étapes pour activer votre accès sécurisé à la plateforme de gestion et de
            collaboration.
          </p>
        </div>
      </div>

      <div className="auth-form-wrapper">
        <div className="auth-form-container">
          <div className="form-header">
            <h2>Activer mon compte ✨</h2>
            <div className="step-indicator">
              <span className={`step-badge ${step === 1 ? 'active' : ''}`}>Étape 1 sur 2</span>
              <span className={`step-badge ${step === 2 ? 'active' : ''}`}>Étape 2 sur 2</span>
            </div>
          </div>

          {erreur && <div className="info-box" role="alert">{erreur}</div>}

          {step === 1 ? (
            <form onSubmit={handleStep1Submit} className="auth-form">
              {champ('lastName', 'Nom')}
              {champ('firstName', 'Prénom')}
              {champ('email', 'Adresse E-mail', 'email', { placeholder: 'exemple@esprit.tn' })}
              <button type="submit" className="btn-primary" disabled={chargement}>
                {chargement ? 'Envoi…' : 'Recevoir mon code'}
              </button>
              <div className="form-footer">
                <p>
                  Déjà activé ? <Link to="/login" className="login-link">Se connecter</Link>
                </p>
              </div>
            </form>
          ) : (
            <form onSubmit={handleStep2Submit} className="auth-form">
              <div className="info-box">{message}</div>
              {champ('generatedId', 'Code reçu par e-mail')}
              {champ('password', 'Mot de passe (8 caractères minimum)', 'password', { minLength: 8, maxLength: 64 })}
              {champ('confirmPassword', 'Confirmer le mot de passe', 'password')}
              <div className="checkbox-group">
                <label className="checkbox-container">
                  <input
                    type="checkbox"
                    name="acceptTerms"
                    checked={formData.acceptTerms}
                    onChange={handleChange}
                    required
                  />
                  <span>J'accepte l'utilisation de mes données personnelles</span>
                </label>
              </div>
              <div className="button-group">
                <button type="button" className="btn-secondary" onClick={() => { setErreur(''); setStep(1); }}>
                  Retour
                </button>
                <button type="submit" className="btn-primary" disabled={chargement}>
                  {chargement ? 'Activation…' : 'Activer mon compte'}
                </button>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};

export default ActivateAccount;
