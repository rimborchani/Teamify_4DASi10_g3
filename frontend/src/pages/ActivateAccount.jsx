import React, { useState } from 'react';
import './Auth.css';
import Logo from '../components/Logo';

const ActivateAccount = () => {
  const [step, setStep] = useState(1);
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
  };

  const handleStep1Submit = (e) => {
    e.preventDefault();
      setStep(2);
  };

  const handleStep2Submit = (e) => {
    e.preventDefault();
    if (formData.password !== formData.confirmPassword) {
      return;
    }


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

            <form onSubmit={handleStep1Submit} className="auth-form">
              </button>
              <div className="form-footer">
                <p>
                  Déjà activé ? <Link to="/login" className="login-link">Se connecter</Link>
                </p>
              </div>
            </form>
            <form onSubmit={handleStep2Submit} className="auth-form">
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
                  Retour
                </button>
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