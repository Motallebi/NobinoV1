package com.smcdeveloper.nobinoapp.ui.screens.profile

import com.smcdeveloper.nobinoapp.data.model.avatar.Avatar
import com.smcdeveloper.nobinoapp.data.model.profile.ActiveUserProfile


data class ProfileUiState(

    val activeProfileId:Int,
    val profileList:List<ActiveUserProfile>,
    val enableAddNewProfile:Boolean,
    val isProfileEnabled:Boolean,



)

data class AvatarScreenState(
    val isLoading: Boolean = false,
    val avatarList:List<Avatar.AvatarData>,
    val avatarId:Int=7,
    val errorMessage: String?=null,
    val navigateToOtpRequestId: String? = null // This will trigger navigation


)


// This is the single state object for the entire screen
data class EditProfileScreenState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val originalUserInfo: UserInformation = UserInformation(), // Data from the server
    val editedUserInfo: UserInformation = UserInformation(),
    val isEditingEnabled: Boolean = false,
    val activeEditingField: EditingField = EditingField.NONE





)
{
    // This property checks if any field has been changed.
    val hasChanges: Boolean
        get() = originalUserInfo != editedUserInfo

    // This property checks if ANY field is being edited. This will show the global buttons.
    val isAnyFieldEditing: Boolean
        get() = activeEditingField != EditingField.NONE


}


data class UserInformation(
    val userProfileName: String="",
    val userName: String="",
    val userLastName: String="",
    //val userPhone: String="",
    val userEmail: String="",


)


// Enum to define which field can be in an editing state.
enum class EditingField {
    FIRST_NAME,
    LAST_NAME,    EMAIL,
    NONE // Represents that no field is currently being edited
}














fun userProfileToUserInfo(userProfile: UserProfile):UserInformation {
    val userInfo = UserInformation(
        userProfileName = userProfile.mobile,
        userName = userProfile.firstName,
        userLastName = userProfile.lastName,
        //userPhone = userProfile.mobile,
        userEmail = userProfile.email
    )
    return userInfo



}