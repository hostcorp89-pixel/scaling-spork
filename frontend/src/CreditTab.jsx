import React, { useState, useContext } from 'react';
import { AppContext } from './App';

function CreditTab() {
  const { api } = useContext(AppContext);
  const [checkingEligibility, setCheckingEligibility] = useState(false);
  const [requestingCredit, setRequestingCredit] = useState(false);
  const [eligibilityResult, setEligibilityResult] = useState(null);
  const [creditResult, setCreditResult] = useState(null);
  const [error, setError] = useState(null);

  const checkEligibility = async () => {
    if (!api) return;
    
    try {
      setCheckingEligibility(true);
      setError(null);
      const response = await api.get('/credit/check');
      setEligibilityResult(response.data);
    } catch (err) {
      console.error('Error checking credit eligibility:', err);
      setError(err.response?.data?.detail || 'Не удалось проверить возможность получения кредита');
      setEligibilityResult(null);
    } finally {
      setCheckingEligibility(false);
    }
  };

  const requestCredit = async () => {
    if (!api) return;
    
    try {
      setRequestingCredit(true);
      setError(null);
      const response = await api.post('/credit/request');
      setCreditResult(response.data);
    } catch (err) {
      console.error('Error requesting credit:', err);
      setError(err.response?.data?.detail || 'Не удалось запросить кредит');
      setCreditResult(null);
    } finally {
      setRequestingCredit(false);
    }
  };

  return (
    <div className="bg-white shadow overflow-hidden sm:rounded-lg">
      <div className="px-4 py-5 sm:px-6">
        <h3 className="text-lg leading-6 font-medium text-gray-900">Временный кредит</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">Запрос временного кредита при низком балансе</p>
      </div>
      <div className="border-t border-gray-200 px-4 py-5 sm:p-6">
        {error && (
          <div className="rounded-md bg-red-50 p-4 mb-6">
            <div className="flex">
              <div className="flex-shrink-0">
                <svg className="h-5 w-5 text-red-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                  <path fillRule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clipRule="evenodd" />
                </svg>
              </div>
              <div className="ml-3">
                <h3 className="text-sm font-medium text-red-800">{error}</h3>
              </div>
            </div>
          </div>
        )}

        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2">
          <div className="bg-gray-50 p-6 rounded-lg">
            <h4 className="text-lg font-medium text-gray-900 mb-4">Проверить возможность кредита</h4>
            <p className="text-sm text-gray-500 mb-4">
              Проверьте, можете ли вы получить временный кредит на вашем тарифе.
            </p>
            <button
              onClick={checkEligibility}
              disabled={checkingEligibility}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50"
            >
              {checkingEligibility ? (
                <>
                  <div className="inline-block animate-spin rounded-full h-4 w-4 border-t-2 border-b-2 border-white mr-2"></div>
                  Проверка...
                </>
              ) : (
                'Проверить возможность'
              )}
            </button>

            {eligibilityResult && (
              <div className="mt-4 p-4 bg-white border border-gray-200 rounded-md">
                <h5 className="text-sm font-medium text-gray-900 mb-2">Результат проверки:</h5>
                <pre className="text-xs bg-gray-100 p-2 rounded overflow-auto">
                  {JSON.stringify(eligibilityResult, null, 2)}
                </pre>
              </div>
            )}
          </div>

          <div className="bg-gray-50 p-6 rounded-lg">
            <h4 className="text-lg font-medium text-gray-900 mb-4">Запросить кредит</h4>
            <p className="text-sm text-gray-500 mb-4">
              Запросите временный кредит, если он доступен. Это временно увеличит ваш баланс.
            </p>
            <button
              onClick={requestCredit}
              disabled={requestingCredit}
              className="inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500 disabled:opacity-50"
            >
              {requestingCredit ? (
                <>
                  <div className="inline-block animate-spin rounded-full h-4 w-4 border-t-2 border-b-2 border-white mr-2"></div>
                  Запрос...
                </>
              ) : (
                'Запросить кредит'
              )}
            </button>

            {creditResult && (
              <div className="mt-4 p-4 bg-white border border-gray-200 rounded-md">
                <h5 className="text-sm font-medium text-gray-900 mb-2">Результат запроса:</h5>
                <pre className="text-xs bg-gray-100 p-2 rounded overflow-auto">
                  {JSON.stringify(creditResult, null, 2)}
                </pre>
              </div>
            )}
          </div>
        </div>

        <div className="mt-8 bg-yellow-50 p-4 rounded-md">
          <div className="flex">
            <div className="flex-shrink-0">
              <svg className="h-5 w-5 text-yellow-400" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
              </svg>
            </div>
            <div className="ml-3">
              <h3 className="text-sm font-medium text-yellow-800">Важно</h3>
              <div className="mt-2 text-sm text-yellow-700">
                <p>
                  Временный кредит - это услуга, позволяющая временно увеличить ваш баланс 
                  при его отрицательном значении. Кредит автоматически списывается при 
                  следующем пополнении счета.
                </p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default CreditTab;