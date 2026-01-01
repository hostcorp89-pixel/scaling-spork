import React, { useState, useEffect, useContext } from 'react';
import { AppContext } from './App';

function ProfileTab({ userData, refreshProfile }) {
  const { api } = useContext(AppContext);
  const [profileData, setProfileData] = useState(userData);
  const [agentAssigned, setAgentAssigned] = useState(null);
  const [ukvData, setUkvData] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchAdditionalData = async () => {
      if (!api) return;
      
      setLoading(true);
      try {
        // Fetch agent assigned data
        try {
          const agentResponse = await api.get('/agent-assigned');
          setAgentAssigned(agentResponse.data);
        } catch (error) {
          // It's ok if this endpoint is not available for all users
          console.log('Agent assigned data not available:', error.message);
        }
        
        // Fetch UKV data
        try {
          const ukvResponse = await api.get('/ukv');
          setUkvData(ukvResponse.data);
        } catch (error) {
          // It's ok if this endpoint is not available for all users
          console.log('UKV data not available:', error.message);
        }
      } catch (error) {
        console.error('Error fetching additional profile data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchAdditionalData();
  }, [api]);

  // Update profile data when userData prop changes
  useEffect(() => {
    setProfileData(userData);
  }, [userData]);

  return (
    <div className="bg-white shadow overflow-hidden sm:rounded-lg">
      <div className="px-4 py-5 sm:px-6">
        <h3 className="text-lg leading-6 font-medium text-gray-900">Информация о профиле</h3>
        <p className="mt-1 max-w-2xl text-sm text-gray-500">Персональные данные и статус подключения</p>
      </div>
      <div className="border-t border-gray-200">
        <dl>
          <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">ФИО</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              {profileData?.fio || profileData?.fullname || 'Не указано'}
            </dd>
          </div>
          <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">Лицевой счёт</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              {profileData?.account || profileData?.login || 'Не указано'}
            </dd>
          </div>
          <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">Баланс</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              <span className="font-bold text-green-600">{profileData?.balance || '0.00'} ₽</span>
            </dd>
          </div>
          <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">Статус подключения</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              {profileData?.status || profileData?.connect_status || 'Неизвестен'}
            </dd>
          </div>
          <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">Тарифный план</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              {profileData?.tariff || profileData?.tariff_name || 'Не указан'}
            </dd>
          </div>
          <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
            <dt className="text-sm font-medium text-gray-500">Адрес</dt>
            <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
              {profileData?.address || profileData?.full_address || 'Не указан'}
            </dd>
          </div>
          
          {/* Agent assigned data if available */}
          {agentAssigned && Object.keys(agentAssigned).length > 0 && (
            <div className="bg-gray-50 px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Данные контрагента</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
                <pre className="text-xs bg-gray-100 p-2 rounded">{JSON.stringify(agentAssigned, null, 2)}</pre>
              </dd>
            </div>
          )}
          
          {/* UKV data if available */}
          {ukvData && Object.keys(ukvData).length > 0 && (
            <div className="bg-white px-4 py-5 sm:grid sm:grid-cols-3 sm:gap-4 sm:px-6">
              <dt className="text-sm font-medium text-gray-500">Данные УКВ</dt>
              <dd className="mt-1 text-sm text-gray-900 sm:mt-0 sm:col-span-2">
                <pre className="text-xs bg-gray-100 p-2 rounded">{JSON.stringify(ukvData, null, 2)}</pre>
              </dd>
            </div>
          )}
        </dl>
      </div>
    </div>
  );
}

export default ProfileTab;